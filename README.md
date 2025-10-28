# Monitoring & Alerting in a Spring Boot Application

This sample shows how to expose Spring Boot Actuator metrics to **Prometheus**, visualize them in **Grafana**, and create an **email alert** on CPU usage.

## Part 1: Application Setup
### Run the app
```bash
mvn spring-boot:run
# or: mvn -DskipTests package && java -jar target/monitoring-demo-0.0.1-SNAPSHOT.jar
```

Dependencies:
- `spring-boot-starter-actuator`
- `micrometer-registry-prometheus`

Actuator endpoints (verify in browser):
- http://localhost:8080/actuator
- http://localhost:8080/actuator/prometheus

Optional endpoints for manual testing:
- `GET /` — simple status JSON
- `GET /api/users` — dummy data
- `GET /stress?seconds=20&threads=2` — simulate CPU load to trigger alerts

## Part 2: Prometheus
1. Download Prometheus: https://prometheus.io/download/
2. Use the provided `prometheus.yml` (copy to your Prometheus folder if needed):
```yaml
global:
  scrape_interval: 5s

scrape_configs:
  - job_name: 'springboot-app'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
```
3. Run Prometheus from its directory:
```bash
./prometheus --config.file=prometheus.yml
```
4. Open Prometheus UI: http://localhost:9090 and try queries like:
   - `http_server_requests_seconds_count`
   - `jvm_memory_used_bytes`
   - `system_cpu_usage`

## Part 3: Grafana
1. Install Grafana: https://grafana.com/grafana/download
2. Open Grafana: http://localhost:3000 (default login: admin / admin)
3. Add **Prometheus** data source:
   - URL: `http://localhost:9090`
4. Create a **Dashboard** and add panels for:
   - `jvm_memory_used_bytes`
   - `http_server_requests_seconds_count`
   - `system_cpu_usage`

## Part 4: Create an Alert (Grafana unified alerting)
1. In Grafana → **Alerting** → **Alert rules** → **Create alert rule**.
2. **Query**: use `system_cpu_usage` from your Prometheus data source.
3. **Condition**: `WHEN avg() OF query(A, 5m, now) IS ABOVE 0.7`
4. **Notification channel**:
   - Alerting → **Contact points** → **New contact point**
   - Type: **Email**, put your test email
   - (If using local Grafana, configure SMTP in Grafana `grafana.ini` or via env vars.)
5. Link this contact point to your alert rule.
6. **Trigger the alert** by loading CPU:
   ```bash
   # In the app terminal or browser trigger:
   curl "http://localhost:8080/stress?seconds=45&threads=4"
   ```

## Part 5: What to Submit
- Screenshot of **/actuator/health** and **/actuator/prometheus**
- Screenshot of **Prometheus → Targets** showing the app **UP**
- Grafana dashboard showing **JVM memory** and **CPU usage**
- Screenshot or short note confirming you received the **email alert**

## (Optional) Docker Compose for Prometheus + Grafana
Create a `docker-compose.yml` with Prometheus and Grafana services and mount `prometheus.yml`:
```yaml
services:
  prometheus:
    image: prom/prometheus:latest
    ports:
      - "9090:9090"
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml
  grafana:
    image: grafana/grafana-oss:latest
    ports:
      - "3000:3000"
```
Start them:
```bash
docker compose up -d
```
Then configure the Prometheus data source in Grafana (URL: `http://prometheus:9090` if using the compose network, or `http://localhost:9090` if you connect from your host browser).

## Tips
- If metrics are missing, confirm `micrometer-registry-prometheus` is on the classpath and `/actuator/prometheus` is reachable.
- CPU usage metric name in Prometheus will be `system_cpu_usage` (0.0–1.0). On some systems, also check `process_cpu_usage`.

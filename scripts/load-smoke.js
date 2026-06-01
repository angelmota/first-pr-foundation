/**
 * k6 load smoke — public GET /programs
 *
 * Requires API running (Docker stack or local Spring Boot).
 *
 *   k6 run scripts/load-smoke.js
 *   API_BASE_URL=http://localhost:8080 k6 run scripts/load-smoke.js
 */
import http from "k6/http";
import { check, sleep } from "k6";

const API_BASE = __ENV.API_BASE_URL || "http://localhost:8080";

export const options = {
  vus: 5,
  duration: "10s",
  thresholds: {
    http_req_failed: ["rate<0.01"],
    http_req_duration: ["p(95)<800"],
  },
};

export default function () {
  const response = http.get(`${API_BASE}/api/v1/public/programs`);
  check(response, {
    "status is 200": (r) => r.status === 200,
    "body is JSON array": (r) => {
      try {
        return Array.isArray(JSON.parse(r.body));
      } catch {
        return false;
      }
    },
  });
  sleep(0.3);
}

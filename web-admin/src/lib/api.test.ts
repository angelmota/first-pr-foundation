import { describe, it, expect } from "vitest";
import { http, HttpResponse } from "msw";
import { listPrograms } from "@/lib/api";
import { adminKeycloak } from "@/test/keycloak";
import { server } from "@/test/msw/server";
import { API_BASE, programsErrorHandler } from "@/test/msw/handlers";

describe("api", () => {
  it("listPrograms_attachesBearerToken", async () => {
    let authHeader: string | null = null;
    server.use(
      http.get(`${API_BASE}/api/v1/admin/programs`, ({ request }) => {
        authHeader = request.headers.get("Authorization");
        return HttpResponse.json([]);
      }),
    );

    await listPrograms(adminKeycloak);
    expect(authHeader).toBe("Bearer test-token");
  });

  it("listPrograms_surfacesApiDetailOnError", async () => {
    server.use(programsErrorHandler("Insufficient permissions"));
    await expect(listPrograms(adminKeycloak)).rejects.toThrow("Insufficient permissions");
  });

  it("listPrograms_throwsWhenNotAuthenticated", async () => {
    const keycloak = {
      ...adminKeycloak,
      token: undefined,
      updateToken: async () => true,
    };
    await expect(listPrograms(keycloak)).rejects.toThrow("Not authenticated");
  });
});

import { describe, it, expect, vi, beforeEach } from "vitest";
import { NextRequest } from "next/server";
import { POST } from "@/app/api/revalidate/route";

vi.mock("next/cache", () => ({
  revalidatePath: vi.fn(),
}));

import { revalidatePath } from "next/cache";

describe("revalidate route", () => {
  beforeEach(() => {
    vi.mocked(revalidatePath).mockClear();
  });

  function createRequest(secret: string | null, body: object) {
    const headers = new Headers({ "Content-Type": "application/json" });
    if (secret !== null) {
      headers.set("X-Revalidate-Secret", secret);
    }
    return new NextRequest("http://localhost:3000/api/revalidate", {
      method: "POST",
      headers,
      body: JSON.stringify(body),
    });
  }

  it("rejectsWrongSecret_with401", async () => {
    const response = await POST(createRequest("wrong-secret", { paths: ["/programs"] }));
    expect(response.status).toBe(401);
    expect(await response.json()).toEqual({ message: "Invalid secret" });
    expect(revalidatePath).not.toHaveBeenCalled();
  });

  it("acceptsValidSecret_andRevalidatesPaths", async () => {
    const response = await POST(
      createRequest(process.env.REVALIDATE_SECRET!, { paths: ["/programs", "/"] }),
    );
    expect(response.status).toBe(200);
    expect(await response.json()).toEqual({ revalidated: true, paths: ["/programs", "/"] });
    expect(revalidatePath).toHaveBeenCalledWith("/programs");
    expect(revalidatePath).toHaveBeenCalledWith("/");
  });
});

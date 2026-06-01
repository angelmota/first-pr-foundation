import { NextRequest, NextResponse } from "next/server";
import { revalidatePath } from "next/cache";

type RevalidateRequest = {
  paths?: string[];
};

export async function POST(request: NextRequest) {
  const secret = request.headers.get("X-Revalidate-Secret");
  if (secret !== process.env.REVALIDATE_SECRET) {
    return NextResponse.json({ message: "Invalid secret" }, { status: 401 });
  }

  const body = (await request.json()) as RevalidateRequest;
  const paths = body.paths ?? ["/"];

  for (const path of paths) {
    revalidatePath(path);
  }

  return NextResponse.json({ revalidated: true, paths });
}

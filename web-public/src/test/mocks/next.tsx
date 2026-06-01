import type { ReactNode } from "react";
import { vi } from "vitest";

vi.mock("next/link", () => ({
  default: ({
    children,
    href,
    className,
    ...props
  }: {
    children: ReactNode;
    href: string;
    className?: string;
  }) => (
    <a href={href} className={className} {...props}>
      {children}
    </a>
  ),
}));

export const notFoundMock = vi.fn(() => {
  const error = new Error("NEXT_NOT_FOUND");
  error.name = "NEXT_NOT_FOUND";
  throw error;
});

vi.mock("next/navigation", () => ({
  usePathname: () => "/",
  notFound: () => notFoundMock(),
}));

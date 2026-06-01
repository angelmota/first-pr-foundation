import type { ReactNode } from "react";
import { vi } from "vitest";

export const routerPushMock = vi.fn();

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

vi.mock("next/navigation", () => ({
  usePathname: () => "/",
  useRouter: () => ({ push: routerPushMock }),
  useParams: () => ({ id: "a1000000-0000-4000-8000-000000000001" }),
}));

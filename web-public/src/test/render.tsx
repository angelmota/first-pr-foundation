import { render, type RenderOptions } from "@testing-library/react";
import type { ReactElement, ReactNode } from "react";

type WrapperProps = {
  children: ReactNode;
};

function PublicProviders({ children }: WrapperProps) {
  return <>{children}</>;
}

export function renderWithProviders(ui: ReactElement, options?: Omit<RenderOptions, "wrapper">) {
  return render(ui, { wrapper: PublicProviders, ...options });
}

export * from "@testing-library/react";

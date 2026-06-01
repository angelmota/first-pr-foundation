import { describe, it, expect } from "vitest";
import { render, screen } from "@/test/render";
import { FormField, inputErrorClass } from "@/components/FormField";

describe("FormField", () => {
  it("rendersLabelHintAndError", () => {
    render(
      <FormField label="Slug" hint="lowercase-kebab-case" error="Slug is required.">
        <input aria-label="Slug input" className={inputErrorClass} />
      </FormField>,
    );

    expect(screen.getByText("Slug")).toBeInTheDocument();
    expect(screen.getByText("lowercase-kebab-case")).toBeInTheDocument();
    expect(screen.getByText("Slug is required.")).toHaveClass("text-red-600");
    expect(screen.getByLabelText("Slug input")).toHaveClass("admin-input-error");
  });
});

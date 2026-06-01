import { describe, it, expect } from "vitest";
import userEvent from "@testing-library/user-event";
import { renderWithProviders, screen, waitFor } from "@/test/render";
import ProgramsPage from "@/app/programs/page";
import { server } from "@/test/msw/server";
import { emptyProgramsHandler } from "@/test/msw/handlers";
import { programDetail } from "@/test/msw/fixtures";

describe("Programs page", () => {
  it("rendersProgramTable_andNewProgramButton", async () => {
    renderWithProviders(<ProgramsPage />);

    expect(await screen.findByRole("heading", { level: 1, name: "Programs" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "New program" })).toHaveAttribute(
      "href",
      "/programs/new",
    );
    expect(screen.getByText(programDetail.title)).toBeInTheDocument();
    expect(screen.getByText("PUBLISHED")).toBeInTheDocument();
  });

  it("showsEmptyState_whenNoPrograms", async () => {
    server.use(emptyProgramsHandler());
    renderWithProviders(<ProgramsPage />);

    expect(await screen.findByText("No programs yet. Create your first draft.")).toBeInTheDocument();
  });
});

describe("New program page", () => {
  it("blocksSubmit_andShowsFieldErrors_whenInvalid", async () => {
    const user = userEvent.setup();
    const NewProgramPage = (await import("@/app/programs/new/page")).default;
    renderWithProviders(<NewProgramPage />);

    await user.click(screen.getByRole("button", { name: "Create draft" }));

    expect(await screen.findByText("Slug is required.")).toBeInTheDocument();
    expect(screen.getByText("Title is required.")).toBeInTheDocument();
  });
});

describe("Edit program page", () => {
  it("blocksSave_whenRequiredFieldsCleared", async () => {
    const user = userEvent.setup();
    const EditProgramPage = (await import("@/app/programs/[id]/edit/page")).default;
    renderWithProviders(<EditProgramPage />);

    const titleInput = await screen.findByDisplayValue(programDetail.title);
    await user.clear(titleInput);
    await user.click(screen.getByRole("button", { name: "Save changes" }));

    expect(await screen.findByText("Title is required.")).toBeInTheDocument();
  });
});

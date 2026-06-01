import { describe, it, expect } from "vitest";
import userEvent from "@testing-library/user-event";
import { renderWithProviders, screen, waitFor, within } from "@/test/render";
import FaqsPage from "@/app/faqs/page";
import { adminKeycloak, commsEditorKeycloak } from "@/test/keycloak";
import { server } from "@/test/msw/server";
import { emptyFaqsHandler } from "@/test/msw/handlers";
import { faqEntry } from "@/test/msw/fixtures";

describe("FAQs page", () => {
  it("rendersExistingFaq_andCreateForm", async () => {
    renderWithProviders(<FaqsPage />);

    expect(await screen.findByText(faqEntry.question)).toBeInTheDocument();
    expect(screen.getByRole("heading", { level: 2, name: "Add FAQ" })).toBeInTheDocument();
  });

  it("blocksCreate_whenQuestionMissing", async () => {
    const user = userEvent.setup();
    renderWithProviders(<FaqsPage />);

    await user.click(await screen.findByRole("button", { name: "Add FAQ" }));

    expect(await screen.findByText("Question is required.")).toBeInTheDocument();
  });

  it("showsDeleteButton_onlyForAdmin", async () => {
    server.use(emptyFaqsHandler());
    const { unmount } = renderWithProviders(<FaqsPage />, { keycloak: commsEditorKeycloak });
    await waitFor(() => {
      expect(screen.queryByRole("button", { name: "Delete" })).not.toBeInTheDocument();
    });
    unmount();

    server.resetHandlers();
    renderWithProviders(<FaqsPage />, { keycloak: adminKeycloak });
    const faqItem = await screen.findByText(faqEntry.question);
    expect(within(faqItem.closest("li")!).getByRole("button", { name: "Delete" })).toBeInTheDocument();
  });
});

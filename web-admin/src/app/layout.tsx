import type { Metadata } from "next";
import { AdminHeader } from "@/components/AdminHeader";
import { KeycloakProvider } from "@/components/KeycloakProvider";
import "./globals.css";

export const metadata: Metadata = {
  title: "First PR Foundation Admin",
  description: "Program and communications portal for staff.",
  icons: {
    icon: [{ url: "/fpr-logo-mark.svg", type: "image/svg+xml" }],
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="min-h-screen antialiased text-slate-900">
        <KeycloakProvider>
          <div className="flex min-h-screen flex-col">
            <AdminHeader />
            <main className="admin-shell">{children}</main>
          </div>
        </KeycloakProvider>
      </body>
    </html>
  );
}

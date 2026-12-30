import { AppLayout } from "@/components/layouts/AppLayout";
import { ErrorBoundary } from "@/components/ErrorBoundary";

export default function WorkspaceLayout({ children }: { children: React.ReactNode }) {
  return (
    <ErrorBoundary>
      <AppLayout>{children}</AppLayout>
    </ErrorBoundary>
  );
}
import { Dashboard } from "@/components/admin/dashboard";

// The panel shows a page only after the login check
export const instant = false;

export default function DashboardPage() {
  return <Dashboard />;
}

"use client";

import { ArrowLeft, MapPin, Phone } from "lucide-react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { LoadError } from "@/components/shared/feedback";
import { Skeleton } from "@/components/ui/skeleton";
import { dateText, phoneText } from "@/lib/format";
import type { CustomerDetail } from "@/lib/types";
import { useLoad } from "@/lib/use-api";
import { OrderTable } from "./order-table";
import { Card } from "./parts";
import { PanelPage } from "./shell";
import { ListBox } from "./table";

export function CustomerView() {
  const { id } = useParams<{ id: string }>();
  const { data: customer, error, reload } = useLoad<CustomerDetail>(`/api/admin/customers/${id}`);

  if (!customer)
    return <PanelPage title="អតិថិជន">{error ? <LoadError error={error} onRetry={reload} /> : <Skeleton className="h-96" />}</PanelPage>;

  return (
    <PanelPage title={customer.fullName}>
      <Link href="/admin/customers" className="inline-flex items-center gap-2 self-start text-sm font-semibold hover:underline"><ArrowLeft className="size-4" aria-hidden />អតិថិជនទាំងអស់</Link>
      <Card>
        <ul className="flex flex-wrap gap-x-8 gap-y-3 text-sm">
          <li><a href={`tel:${customer.phone}`} className="inline-flex items-center gap-2 font-semibold underline underline-offset-4"><Phone className="size-4" aria-hidden />{phoneText(customer.phone)}</a></li>
          {customer.latestAddress && <li className="flex items-start gap-2"><MapPin className="mt-1 size-4 shrink-0" aria-hidden />{customer.latestAddress}</li>}
          <li className="text-muted-foreground">ទិញលើកដំបូង {dateText(customer.createdAt)}</li>
        </ul>
      </Card>
      <ListBox title="ប្រវត្តិទិញទំនិញ"><OrderTable orders={customer.orders} /></ListBox>
    </PanelPage>
  );
}

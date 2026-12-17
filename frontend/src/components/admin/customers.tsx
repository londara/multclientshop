"use client";

import { HeartHandshake, UserPlus, Users } from "lucide-react";
import Link from "next/link";
import { Empty, LoadError } from "@/components/shared/feedback";
import { SearchForm } from "@/components/shared/search-form";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { dateText, money, phoneText } from "@/lib/format";
import type { CustomerList } from "@/lib/types";
import { useLoad } from "@/lib/use-api";
import { useFilters } from "@/lib/use-filters";
import { StatCard } from "./parts";
import { Initial, PanelPage } from "./shell";
import { Cell, ListBox, Pages, Row, Table } from "./table";

const HEADS = ["ឈ្មោះអតិថិជន", "លេខទូរស័ព្ទ", "អាសយដ្ឋានដឹកជញ្ជូន", "ចំនួនការកុម្ម៉ង់", "ការចំណាយសរុប", "ទិញលើកដំបូង", "សកម្មភាព"];

export function Customers() {
  const filters = useFilters();
  const { data, error, loading, reload } = useLoad<CustomerList>(`/api/admin/customers?${filters.query(["search"], 10)}`, true);

  return (
    <PanelPage title="អតិថិជន" actions={<SearchForm value={filters.get("search")} placeholder="ស្វែងរកឈ្មោះ ឬលេខទូរស័ព្ទ..." onSearch={(search) => filters.set({ search })} className="md:w-80" />}>
      {error ? <LoadError error={error} onRetry={reload} /> : !data ? <Skeleton className="h-96" /> : (
        <>
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 sm:gap-4 xl:gap-7">
            <StatCard label="អតិថិជនសរុប" value={data.totalCustomers} Icon={Users} />
            <StatCard label="អតិថិជនថ្មីខែនេះ" value={data.newThisMonth} Icon={UserPlus} />
            <StatCard label="អតិថិជនទិញញឹកញាប់" value={data.frequentCustomers} Icon={HeartHandshake} />
          </div>
          <ListBox footer={<Pages page={data.customers} unit="អតិថិជន" onChange={(page) => filters.set({ page })} />}>
            {data.customers.items.length === 0 ? <Empty text="រកមិនឃើញអតិថិជនទេ។" Icon={Users} /> : (
              <Table heads={HEADS} busy={loading}>
                {data.customers.items.map((c) => (
                  <Row key={c.id}>
                    <Cell label={HEADS[0]} className="font-heading text-base font-semibold">
                      <span className="inline-flex items-center gap-2">
                        <Initial name={c.fullName} />{c.fullName}
                        {c.frequent && <Badge className="bg-peach text-peach-ink">ញឹកញាប់</Badge>}
                      </span>
                    </Cell>
                    <Cell label={HEADS[1]} className="whitespace-nowrap text-muted-foreground tabular-nums">{phoneText(c.phone)}</Cell>
                    <Cell label={HEADS[2]} className="xl:max-w-64 text-muted-foreground">{c.latestAddress}</Cell>
                    <Cell label={HEADS[3]} className="font-heading text-xs font-semibold">{c.orderCount} ដង</Cell>
                    <Cell label={HEADS[4]} className="font-heading font-semibold text-price tabular-nums">{money(c.totalSpentCents)}</Cell>
                    <Cell label={HEADS[5]} className="whitespace-nowrap text-muted-foreground">{dateText(c.createdAt)}</Cell>
                    <Cell label={HEADS[6]}>
                      <Button asChild variant="secondary" size="pill"><Link href={`/admin/customers/${c.id}`} aria-label={`មើលប្រវត្តិទិញ ${c.fullName}`}>មើលប្រវត្តិទិញ</Link></Button>
                    </Cell>
                  </Row>
                ))}
              </Table>
            )}
          </ListBox>
        </>
      )}
    </PanelPage>
  );
}

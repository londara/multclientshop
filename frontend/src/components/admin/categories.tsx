"use client";

import { Plus } from "lucide-react";
import { useLayoutEffect, useState } from "react";
import { Empty, FormError, LoadError } from "@/components/shared/feedback";
import { TextArea, TextField, Toggle } from "@/components/shared/fields";
import { Photo } from "@/components/shared/photo";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { api, upload } from "@/lib/client-api";
import { messageFor } from "@/lib/messages";
import { notify } from "@/lib/notice";
import type { AdminCategory } from "@/lib/types";
import { updateShop, useAction, useLoad } from "@/lib/use-api";
import { ImageDrop } from "./image-button";
import { ActionDialog, AuditNote, Card } from "./parts";
import { PanelPage, usePanel } from "./shell";
import { Cell, ListBox, Row, Table } from "./table";

const HEADS = ["រូបភាព", "ឈ្មោះប្រភេទ", "ចំនួនផលិតផល", "ស្ថានភាព", "សកម្មភាព"];

export function Categories() {
  const { isAdmin } = usePanel();
  const { data, error, reload } = useLoad<AdminCategory[]>("/api/admin/categories", true);
  const [editing, setEditing] = useState<AdminCategory | null>(null);
  const [deleting, setDeleting] = useState<AdminCategory | null>(null);
  const [formKey, setFormKey] = useState(0);

  useLayoutEffect(() => () => setDeleting(null), []);

  function openForm(category: AdminCategory | null) {
    setEditing(category);
    setFormKey((n) => n + 1);
    document.getElementById("category-form")?.scrollIntoView({ behavior: "smooth", block: "center" });
  }

  return (
    <PanelPage title="ប្រភេទផលិតផល" actions={isAdmin && <Button onClick={() => openForm(null)}><Plus aria-hidden />បន្ថែមប្រភេទថ្មី</Button>}>
      {error ? <LoadError error={error} onRetry={reload} /> : !data ? <Skeleton className="h-96" /> : (
        <div className={`grid items-start gap-7 ${isAdmin ? "xl:grid-cols-[2fr_1fr]" : ""}`}>
          <ListBox>
            {data.length === 0 ? <Empty text="មិនទាន់មានប្រភេទទេ។" /> : (
              <Table heads={isAdmin ? HEADS : HEADS.slice(0, 4)}>
                {data.map((c) => (
                  <Row key={c.id}>
                    <Cell label={HEADS[0]}><Photo src={c.imageUrl} alt="" className="size-12 rounded-lg border" /></Cell>
                    <Cell label={HEADS[1]} className="font-heading text-base font-semibold">{c.name}</Cell>
                    <Cell label={HEADS[2]} className="text-muted-foreground">{c.productCount} មុខ</Cell>
                    <Cell label={HEADS[3]}><Badge className={c.active ? "bg-peach text-peach-ink" : "bg-sand text-muted-foreground"}>{c.active ? "សកម្ម" : "បិទ"}</Badge></Cell>
                    {isAdmin && (
                      <Cell label={HEADS[4]}>
                        <span className="flex gap-1">
                          <Button variant="secondary" size="pill" onClick={() => openForm(c)}>កែប្រែ</Button>
                          <Button variant="soft" size="pill" onClick={() => setDeleting(c)}>លុប</Button>
                        </span>
                      </Cell>
                    )}
                  </Row>
                ))}
              </Table>
            )}
          </ListBox>
          {isAdmin && (
            <div id="category-form">
              <CategoryForm key={formKey} category={editing} onSaved={() => { openForm(null); reload(); }} onCancel={() => openForm(null)} />
            </div>
          )}
        </div>
      )}

      {deleting && (
        <ActionDialog
          title="លុបប្រភេទ"
          confirm="លុប"
          danger
          onClose={() => setDeleting(null)}
          onConfirm={async () => {
            await api("DELETE", `/api/admin/categories/${deleting.id}`);
            notify("បានលុប");
            if (editing?.id === deleting.id) openForm(null);
            reload();
            await updateShop();
          }}
        >
          <p>លុប «{deleting.name}» មែនទេ?</p>
        </ActionDialog>
      )}
    </PanelPage>
  );
}

type FormProps = { category: AdminCategory | null; onSaved: () => void; onCancel: () => void };

function CategoryForm({ category, onSaved, onCancel }: FormProps) {
  const { run, busy, message, fields } = useAction();
  const [active, setActive] = useState(category?.active ?? true);
  const [photo, setPhoto] = useState<File | null>(null);
  const [preview, setPreview] = useState(category?.imageUrl ?? null);
  const [wrong, setWrong] = useState("");

  function choose([file]: File[]) {
    setWrong("");
    setPhoto(file);
    const reader = new FileReader();
    reader.onload = () => setPreview(String(reader.result));
    reader.readAsDataURL(file);
  }

  async function submit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await run(async () => {
      const body = { name: form.get("name"), description: form.get("description"), active, sortOrder: Number(form.get("sortOrder")) };
      const saved = category
        ? await api<AdminCategory>("PUT", `/api/admin/categories/${category.id}`, body)
        : await api<AdminCategory>("POST", "/api/admin/categories", body);
      try {
        if (photo) await upload(`/api/admin/categories/${saved.id}/image`, photo);
        notify("បានរក្សាទុក");
      } catch (e) {
        // The category is saved already. Sending the form again would create a second one
        notify(`បានរក្សាទុកប្រភេទ តែរូបភាពមិនបាន៖ ${messageFor(e)}`, true);
      }
      onSaved();
      await updateShop();
    });
  }

  return (
    <Card title={category ? `កែប្រែ៖ ${category.name}` : "បង្កើតប្រភេទថ្មី"}>
      <form onSubmit={submit} className="flex flex-col gap-4">
        <TextField label="ឈ្មោះប្រភេទ" name="name" required maxLength={100} placeholder="ឧ. ដើមឈើតូចៗលើតុ" defaultValue={category?.name} error={fields.name} />
        <TextArea label="ការពិពណ៌នាខ្លី" name="description" maxLength={500} placeholder="សរសេរការពិពណ៌នាខ្លីអំពីប្រភេទផលិតផលនេះ..." defaultValue={category?.description ?? ""} error={fields.description} />
        <div className="flex flex-col gap-2">
          <span className="font-heading text-sm font-semibold">រូបភាពប្រភេទ</span>
          <ImageDrop text={preview ? "ប្តូររូបភាព" : "បញ្ចូលរូបភាពប្រភេទ"} preview={preview} onChoose={choose} onWrong={setWrong} />
        </div>
        <div className="grid grid-cols-2 items-end gap-4">
          <TextField label="លំដាប់" name="sortOrder" type="number" required defaultValue={category?.sortOrder ?? 0} title="លេខតូចបង្ហាញមុន" error={fields.sortOrder} />
          <div className="flex h-10 items-center"><Toggle label="បង្ហាញក្នុងហាង" text="បង្ហាញក្នុងហាង" checked={active} onChange={setActive} /></div>
        </div>
        <FormError text={wrong || message} />
        <Button type="submit" size="lg" busy={busy}>រក្សាទុក</Button>
        {category && <Button variant="outline" onClick={onCancel}>បោះបង់</Button>}
        {category && <AuditNote audit={category.audit} />}
      </form>
    </Card>
  );
}

"use client";

import { Star, Trash2 } from "lucide-react";
import { useState } from "react";
import { Empty, FormError } from "@/components/shared/feedback";
import { IconButton } from "@/components/shared/icon-button";
import { api, upload } from "@/lib/client-api";
import { messageFor } from "@/lib/messages";
import type { AdminProduct } from "@/lib/types";
import { updateShop, useAction } from "@/lib/use-api";
import { ImageButton, ImageDrop } from "./image-button";
import { Card } from "./parts";

const MAX_PHOTOS = 10;
const TOO_MANY = `ផលិតផលមួយមានរូបភាពបានច្រើនបំផុត ${MAX_PHOTOS}`;

/**
 * Sends photos one after another, so they keep their order and each request stays small.
 * A photo that fails does not stop the others. Returns the problems.
 */
export async function uploadPhotos(productId: number, files: File[], altText: string) {
  const problems: string[] = [];
  for (const file of files) {
    try {
      await upload(`/api/admin/products/${productId}/images`, file, altText);
    } catch (e) {
      problems.push(`${file.name}៖ ${messageFor(e)}`);
    }
  }
  return problems;
}

/** The photos of a saved product. Each change is saved at once. */
export function ProductPhotos({ product, onChange }: { product: AdminProduct; onChange: () => void }) {
  const { run, busy, message } = useAction();
  const [wrong, setWrong] = useState("");
  const path = `/api/admin/products/${product.id}/images`;
  const ids = product.images.map((i) => i.id);
  const room = MAX_PHOTOS - ids.length;

  const change = (send: () => Promise<unknown>) => {
    setWrong("");
    return run(async () => {
      await send();
      onChange();
      await updateShop();
    });
  };

  function add(files: File[]) {
    void change(async () => {
      const problems = await uploadPhotos(product.id, files.slice(0, room), product.name);
      if (files.length > room) problems.push(TOO_MANY);
      if (problems.length > 0) setWrong(problems.join(" · "));
    });
  }

  return (
    <Card
      title={`រូបភាព (${ids.length}/${MAX_PHOTOS})`}
      actions={<ImageButton text="បន្ថែមរូបភាព" multiple busy={busy} disabled={room <= 0} onChoose={add} onWrong={setWrong} />}
    >
      <FormError text={wrong || message} />
      {ids.length === 0 ? <Empty text="មិនទាន់មានរូបភាពទេ។ អ្នកអាចជ្រើសរើសច្រើនក្នុងពេលតែមួយ។" /> : (
        <PhotoGrid
          photos={product.images.map((i) => ({ key: i.id, src: i.smallImageUrl }))}
          busy={busy}
          onFirst={(id) => change(() => api("PUT", `${path}/order`, { imageIds: [id, ...ids.filter((i) => i !== id)] }))}
          onRemove={(id) => change(() => api("DELETE", `${path}/${id}`))}
        />
      )}
    </Card>
  );
}

/** A photo that is chosen but not sent yet. */
export type NewPhoto = { key: number; src: string; file: File };
let lastKey = 0;

/** The photos of a product that does not exist yet. They are sent after the product is saved. */
export function NewPhotos({ photos, onChange }: { photos: NewPhoto[]; onChange: (photos: NewPhoto[]) => void }) {
  const [wrong, setWrong] = useState("");
  const room = MAX_PHOTOS - photos.length;

  function add(files: File[]) {
    setWrong(files.length > room ? TOO_MANY : "");
    onChange([...photos, ...files.slice(0, room).map((file) => ({ key: ++lastKey, src: URL.createObjectURL(file), file }))]);
  }

  return (
    <Card title={`រូបភាព (${photos.length}/${MAX_PHOTOS})`}>
      <div className="flex flex-col gap-4">
        {room > 0 && <ImageDrop text="ចុច ឬទម្លាក់រូបភាពនៅទីនេះ (អាចជ្រើសរើសច្រើន)" multiple onChoose={add} onWrong={setWrong} />}
        <FormError text={wrong} />
        {photos.length > 0 && (
          <PhotoGrid
            photos={photos}
            onFirst={(key) => onChange([...photos.filter((p) => p.key === key), ...photos.filter((p) => p.key !== key)])}
            onRemove={(key) => {
              URL.revokeObjectURL(photos.find((p) => p.key === key)?.src ?? "");
              setWrong("");
              onChange(photos.filter((p) => p.key !== key));
            }}
          />
        )}
      </div>
    </Card>
  );
}

type GridProps = { photos: { key: number; src: string }[]; busy?: boolean; onFirst: (key: number) => void; onRemove: (key: number) => void };

/** The first photo is the main one: it is shown on the product cards of the shop. */
function PhotoGrid({ photos, busy, onFirst, onRemove }: GridProps) {
  return (
    <ul className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-5">
      {photos.map(({ key, src }, n) => (
        <li key={key} className={`overflow-hidden rounded-lg border bg-soft ${n === 0 ? "border-forest ring-1 ring-forest" : ""}`}>
          {/* eslint-disable-next-line @next/next/no-img-element -- also shows a photo that is not uploaded yet */}
          <img src={src} alt={`រូបភាពទី ${n + 1}`} className="aspect-square w-full object-cover" />
          <div className="flex items-center justify-between bg-white p-2">
            {n === 0 ? <span className="px-2 font-heading text-xs font-semibold text-forest">រូបភាពមេ</span> : (
              <IconButton label="ធ្វើជារូបភាពមេ" disabled={busy} onClick={() => onFirst(key)}><Star aria-hidden /></IconButton>
            )}
            <IconButton label={`លុបរូបភាពទី ${n + 1}`} disabled={busy} onClick={() => onRemove(key)} className="text-destructive"><Trash2 aria-hidden /></IconButton>
          </div>
        </li>
      ))}
    </ul>
  );
}

"use client";

import { useRouter, useSearchParams } from "next/navigation";
import { NativeSelect } from "@/components/ui/native-select";

export function SortSelect({ value }: { value: string }) {
  const router = useRouter();
  const params = useSearchParams();
  function change(sort: string) {
    const next = new URLSearchParams(params);
    next.set("sort", sort);
    next.delete("page");
    router.push(`/products?${next}`);
  }
  return (
    <NativeSelect
      aria-label="តម្រៀបតាម"
      value={value}
      onChange={(e) => change(e.target.value)}
      className="w-auto [&_select]:rounded-full [&_select]:bg-white"
    >
      <option value="newest">ថ្មីបំផុត</option>
      <option value="price">តម្លៃទាបមុន</option>
      <option value="best-selling">លក់ដាច់បំផុត</option>
    </NativeSelect>
  );
}

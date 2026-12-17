"use client";

import { Search } from "lucide-react";
import { InputGroup, InputGroupAddon, InputGroupButton, InputGroupInput } from "@/components/ui/input-group";
import { cn } from "@/lib/utils";

type Props = { value?: string; placeholder: string; onSearch: (words: string) => void; className?: string };

/** The round search field of the shop and the admin. */
export function SearchForm({ value = "", placeholder, onSearch, className }: Props) {
  return (
    <form
      key={value}
      role="search"
      className={cn("w-full", className)}
      onSubmit={(e: React.SubmitEvent<HTMLFormElement>) => {
        e.preventDefault();
        onSearch(String(new FormData(e.currentTarget).get("search")).trim());
      }}
    >
      <InputGroup className="rounded-full">
        <InputGroupInput
          name="search"
          type="search"
          defaultValue={value}
          maxLength={100}
          aria-label={placeholder}
          placeholder={placeholder}
          // An empty field shows the whole list again
          onInput={(e) => value && e.currentTarget.value === "" && onSearch("")}
          className="pl-4"
        />
        <InputGroupAddon align="inline-end">
          <InputGroupButton type="submit" size="icon-sm" aria-label="ស្វែងរក" className="rounded-full pointer-coarse:size-10"><Search aria-hidden /></InputGroupButton>
        </InputGroupAddon>
      </InputGroup>
    </form>
  );
}

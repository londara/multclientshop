"use client";

import { ImagePlus, Upload } from "lucide-react";
import { useRef, useState } from "react";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";

const TYPES = "image/jpeg,image/png,image/webp";
const MAX_BYTES = 5 * 1024 * 1024;

type Props = {
  text: string;
  busy?: boolean;
  disabled?: boolean;
  multiple?: boolean; // more than one photo at once
  onChoose: (files: File[]) => void;
  onWrong: (message: string) => void;
};

/** Checks the photos before sending them. Good ones are used even when another one is wrong. Spring Boot checks again. */
function check(list: FileList | null, { multiple, onChoose, onWrong }: Props) {
  const files = Array.from(list ?? []).slice(0, multiple ? undefined : 1);
  const problem = (file: File) =>
    !file.type || !TYPES.includes(file.type) ? "សូមជ្រើសរើសរូបភាព JPG, PNG ឬ WebP" : file.size > MAX_BYTES ? "រូបភាពធំពេក។ ទំហំអតិបរមាគឺ 5 MB" : "";

  const good = files.filter((f) => !problem(f));
  const wrong = files.find(problem);
  if (good.length > 0) onChoose(good);
  if (wrong) onWrong(`${wrong.name}៖ ${problem(wrong)}`);
}

/** A button that chooses photos. */
export function ImageButton(props: Props) {
  const input = useRef<HTMLInputElement>(null);
  return (
    <>
      <FileInput ref={input} {...props} />
      <Button variant="secondary" size="pill" busy={props.busy} disabled={props.disabled} onClick={() => input.current?.click()}>
        {!props.busy && <Upload aria-hidden />}{props.text}
      </Button>
    </>
  );
}

/** A dashed box: click it, or drop a photo on it. "preview" shows the photo inside the box. */
export function ImageDrop({ preview, ...props }: Props & { preview?: string | null }) {
  const input = useRef<HTMLInputElement>(null);
  const [over, setOver] = useState(false);
  return (
    <>
      <FileInput ref={input} {...props} />
      <button
        type="button"
        disabled={props.disabled || props.busy}
        onClick={() => input.current?.click()}
        onDragOver={(e) => { e.preventDefault(); setOver(true); }}
        onDragLeave={() => setOver(false)}
        onDrop={(e) => { e.preventDefault(); setOver(false); if (!props.disabled && !props.busy) check(e.dataTransfer.files, props); }}
        className={cn(
          "flex min-h-31 w-full flex-col items-center justify-center gap-2 overflow-hidden rounded-lg border-2 border-dashed border-[#8c857b] bg-soft p-4 font-heading text-xs font-semibold transition-colors hover:border-forest hover:bg-leaf disabled:opacity-50",
          over && "border-forest bg-leaf",
        )}
      >
        {preview ? (
          // eslint-disable-next-line @next/next/no-img-element -- also shows a photo that is not uploaded yet
          <img src={preview} alt="" className="max-h-40 rounded-md object-contain" />
        ) : (
          <span className="inline-flex size-10 items-center justify-center rounded-full bg-leaf text-forest"><ImagePlus className="size-5" aria-hidden /></span>
        )}
        {props.busy ? "កំពុងបញ្ជូន..." : props.text}
        <span className="font-sans font-normal text-muted-foreground">JPG, PNG, WebP · 5 MB</span>
      </button>
    </>
  );
}

function FileInput({ ref, ...props }: Props & { ref: React.Ref<HTMLInputElement> }) {
  return (
    <input
      ref={ref}
      type="file"
      accept={TYPES}
      multiple={props.multiple}
      aria-label={props.text}
      className="hidden"
      onChange={(e) => {
        check(e.target.files, props);
        e.target.value = ""; // the same file can be chosen again
      }}
    />
  );
}

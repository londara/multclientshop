import Link from "next/link";
import { buttonVariants } from "@/components/ui/button";

export default function NotFound() {
  return (
    <main className="mx-auto flex min-h-[60vh] max-w-xl flex-col items-center justify-center gap-4 px-4 text-center">
      <h1 className="text-3xl">រកមិនឃើញទំព័រនេះទេ</h1>
      <p className="text-muted-foreground">ទំព័រនេះប្រហែលជាត្រូវបានលុប ឬអាសយដ្ឋានមិនត្រឹមត្រូវ។</p>
      <Link href="/" className={buttonVariants()}>ត្រឡប់ទៅទំព័រដើម</Link>
    </main>
  );
}

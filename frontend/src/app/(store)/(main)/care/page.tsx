import type { Metadata } from "next";
import Link from "next/link";
import { CareCards } from "@/components/store/care-cards";
import { Button } from "@/components/ui/button";

export const metadata: Metadata = { title: "វិធីថែទាំ", description: "ការណែនាំងាយៗសម្រាប់ថែទាំដើមឈើ និងផ្កា" };

export default function CarePage() {
  return (
    <div className="mx-auto flex max-w-7xl flex-col gap-10 px-4 py-6 sm:px-8 sm:py-10">
      <div>
        <h1 className="text-2xl font-bold sm:text-[28px]">វិធីថែទាំ</h1>
        <p className="mt-1 text-muted-foreground">ចំណុចបីដែលដើមឈើគ្រប់ប្រភេទត្រូវការ។</p>
      </div>
      <CareCards
        light="ដាក់ដើមឈើកន្លែងមានពន្លឺ តែជៀសវាងកម្តៅថ្ងៃខ្លាំងនៅពេលថ្ងៃត្រង់។"
        water="ប៉ះដីមុនពេលស្រោចទឹក។ ស្រោចតែនៅពេលដីខាងលើស្ងួត។"
        placement="ជ្រើសរើសកន្លែងមានខ្យល់ចេញចូល ហើយឆ្ងាយពីម៉ាស៊ីនត្រជាក់។"
      />
      <div className="flex flex-col items-start gap-4">
        <p className="text-muted-foreground">ដើមឈើនីមួយៗមានតម្រូវការខុសគ្នា។ សូមអានការណែនាំនៅលើទំព័រផលិតផលនីមួយៗ។</p>
        <Button asChild><Link href="/products">មើលផលិតផល</Link></Button>
      </div>
    </div>
  );
}

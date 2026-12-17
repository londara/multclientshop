"use client";

import Link from "next/link";
import { Button } from "@/components/ui/button";
import { FormError } from "@/components/shared/feedback";
import { TextField } from "@/components/shared/fields";
import { Logo } from "@/components/shared/logo";
import { api } from "@/lib/client-api";
import type { Login } from "@/lib/types";
import { useAction, useInBrowser } from "@/lib/use-api";

export function LoginForm() {
  const { run, busy, message, fields } = useAction();
  const ready = useInBrowser(); // a click before this would reload the page and not log in

  async function submit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await run(async () => {
      const login = await api<Login>("POST", "/api/admin/login", { email: form.get("email"), password: form.get("password") });
      // A full page load: nothing from an earlier login stays in the memory
      window.location.replace(pageBefore() ?? (login.role === "ADMIN" ? "/admin" : "/admin/orders"));
    });
  }

  return (
    // method="post" keeps the password out of the address if JavaScript is not ready yet
    <form method="post" onSubmit={submit} className="flex w-full max-w-md flex-col gap-5 rounded-lg border bg-white p-6 shadow-sm sm:p-10">
      <div className="flex flex-col items-center gap-3 text-center">
        <Logo look="dark" className="size-14" />
        <h1 className="text-2xl font-bold">ចូលគណនី</h1>
        <p className="text-sm text-muted-foreground">សម្រាប់ម្ចាស់ហាង និងបុគ្គលិក</p>
      </div>
      <TextField label="អ៊ីមែល" name="email" type="email" required maxLength={200} autoComplete="username" error={fields.email} />
      <TextField label="ពាក្យសម្ងាត់" name="password" type="password" required maxLength={200} autoComplete="current-password" error={fields.password} />
      <FormError text={message} />
      <Button type="submit" size="lg" busy={busy || !ready}>ចូល</Button>
      <Link href="/" className="text-center text-sm text-muted-foreground hover:underline">ត្រឡប់ទៅហាង</Link>
    </form>
  );
}

/** The admin page that asked for the login. Only our own admin pages are allowed. */
function pageBefore() {
  const next = new URLSearchParams(window.location.search).get("next");
  if (!next) return null;
  const url = new URL(next, window.location.origin);
  const allowed = url.origin === window.location.origin && /^\/admin(\/|$)/.test(url.pathname) && url.pathname !== "/admin/login";
  return allowed ? url.pathname + url.search : null;
}

"use client";

import { LogOut } from "lucide-react";
import { useState } from "react";
import { Button } from "@/components/ui/button";
import { FormError } from "@/components/shared/feedback";
import { TextField } from "@/components/shared/fields";
import { Photo } from "@/components/shared/photo";
import { api, openLoginPage, upload } from "@/lib/client-api";
import { messageFor } from "@/lib/messages";
import { notify } from "@/lib/notice";
import { useAction } from "@/lib/use-api";
import { ImageButton } from "./image-button";
import { Card } from "./parts";
import { PanelPage, usePanel } from "./shell";

const PATH = "/api/admin/me";

export function Account() {
  const { run, busy } = useAction();
  const logout = () =>
    run(async () => {
      try {
        await api("POST", "/api/admin/logout");
        openLoginPage();
      } catch (e) {
        notify(messageFor(e), true);
      }
    });

  return (
    <PanelPage title="គណនីរបស់ខ្ញុំ" actions={<Button variant="outline" busy={busy} onClick={logout}><LogOut className="size-4" aria-hidden />ចាកចេញ</Button>}>
      <div className="grid items-start gap-6 lg:grid-cols-2">
        <Profile />
        <Password />
      </div>
    </PanelPage>
  );
}

function Profile() {
  const { me, reloadMe } = usePanel();
  const profile = useAction();
  const avatar = useAction();
  const [wrong, setWrong] = useState("");
  const [saves, setSaves] = useState(0); // clears the password field

  async function submit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await profile.run(async () => {
      await api("PUT", PATH, { fullName: form.get("fullName"), email: form.get("email"), currentPassword: form.get("currentPassword") });
      // After a new email, Spring Boot ends the login. This request then opens the login page
      await api("GET", PATH);
      notify("បានរក្សាទុក");
      setSaves((n) => n + 1);
      reloadMe();
    });
  }
  const choose = ([file]: File[]) => {
    setWrong("");
    void avatar.run(async () => {
      await upload(`${PATH}/avatar`, file);
      notify("បានប្តូររូបភាព");
      reloadMe();
    });
  };

  return (
    <Card title="ព័ត៌មានផ្ទាល់ខ្លួន">
      <div className="mb-6 flex flex-wrap items-center gap-4">
        <Photo src={me.avatarUrl} alt={me.fullName} className="size-20 rounded-full" />
        <ImageButton text="ប្តូររូបភាព" busy={avatar.busy} onChoose={choose} onWrong={setWrong} />
        <FormError text={wrong || avatar.message} />
      </div>
      <form key={saves} onSubmit={submit} className="flex flex-col gap-4">
        <TextField label="ឈ្មោះពេញ" name="fullName" required maxLength={100} autoComplete="name" defaultValue={me.fullName} error={profile.fields.fullName} />
        <TextField label="អ៊ីមែល" name="email" type="email" required maxLength={200} autoComplete="email" defaultValue={me.email} hint="បើប្តូរអ៊ីមែល អ្នកត្រូវចូលម្តងទៀត" error={profile.fields.email} />
        <TextField label="ពាក្យសម្ងាត់បច្ចុប្បន្ន" name="currentPassword" type="password" required maxLength={200} autoComplete="current-password" error={profile.fields.currentPassword} />
        <FormError text={profile.message} />
        <Button type="submit" busy={profile.busy} className="self-end">រក្សាទុក</Button>
      </form>
    </Card>
  );
}

function Password() {
  const { run, busy, message, fields } = useAction();
  const [again, setAgain] = useState("");

  async function submit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    if (form.get("newPassword") !== form.get("again")) return setAgain("ពាក្យសម្ងាត់ទាំងពីរមិនដូចគ្នាទេ");
    setAgain("");
    await run(async () => {
      await api("PUT", `${PATH}/password`, { currentPassword: form.get("currentPassword"), newPassword: form.get("newPassword") });
      openLoginPage(); // the new password ends every login
    });
  }

  return (
    <Card title="ប្តូរពាក្យសម្ងាត់">
      <form onSubmit={submit} className="flex flex-col gap-4">
        <TextField label="ពាក្យសម្ងាត់បច្ចុប្បន្ន" name="currentPassword" type="password" required maxLength={200} autoComplete="current-password" error={fields.currentPassword} />
        <TextField label="ពាក្យសម្ងាត់ថ្មី" name="newPassword" type="password" required minLength={12} maxLength={200} autoComplete="new-password" hint="យ៉ាងតិច 12 តួអក្សរ" error={fields.newPassword} />
        <TextField label="ពាក្យសម្ងាត់ថ្មីម្តងទៀត" name="again" type="password" required maxLength={200} autoComplete="new-password" error={again} />
        <p className="text-sm text-muted-foreground">បន្ទាប់ពីប្តូរ អ្នកត្រូវចូលម្តងទៀតនៅគ្រប់ឧបករណ៍។</p>
        <FormError text={message} />
        <Button type="submit" busy={busy} className="self-end">ប្តូរពាក្យសម្ងាត់</Button>
      </form>
    </Card>
  );
}

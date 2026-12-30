"use client";

import { Suspense } from "react";
import { VerifyEmail } from "@/views/auth/VerifyEmail";

export default function Page() {
  return (
    <Suspense fallback={null}>
      <VerifyEmail />
    </Suspense>
  );
}

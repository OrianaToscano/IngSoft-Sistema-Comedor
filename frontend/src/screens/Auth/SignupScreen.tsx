import SignupForm from "@/components/form-components/Auth/SignupForm";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";

export const SignupScreen = ()=> {
  return (
      <CommonLayout>
          <SignupForm />
      </CommonLayout>
  );
}

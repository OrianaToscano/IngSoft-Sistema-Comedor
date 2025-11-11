import {Card, CardContent} from "@/components/ui/Card.tsx"
import {CommonLayout} from "@/components/CommonLayout/CommonLayout.tsx"
import {InfoBody, InfoSection, InfoTitle} from "@/components/InfoSection/InfoSection.tsx"

import UpdateRoleForm from "@/components/form-components/EmployeeManagement/UpdateRoleForm.tsx"


export const EmployeeManagementScreen = () => {
    return (<CommonLayout>
        <main className="min-h-screen bg-background">
            <InfoSection>
                <InfoTitle>Gestión de empleados</InfoTitle>
                <InfoBody>
                    Administra los empleados del comedor. Aumenta el rol de un usuario a empleado o disminuye el rol de
                    un empleado a usuario (para despedirlo).
                </InfoBody>
            </InfoSection>

            <section className="container mx-auto px-4 pb-16">
                <div className="space-y-8">
                    <div>
                        <Card>
                            <CardContent className="pt-6">
                                <h3 className="text-xl font-semibold mb-2 text-pretty">Administrar roles</h3>
                                <p className="text-foreground/80 mb-4 leading-relaxed">
                                    Usa este formulario para aumentar o disminuir el rol de un usuario.
                                </p>
                                <UpdateRoleForm/>
                            </CardContent>
                        </Card>
                    </div>
                </div>
            </section>
        </main>
    </CommonLayout>)
}

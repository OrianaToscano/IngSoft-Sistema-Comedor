import { useState } from "react";
import { usePurchasableMenu } from "@/services/PurchasableServices";
import type { Purchasable } from "@/models/Purchasable";
import { PromoFactoryMap } from "@/models/PromoBuild/PromoFactories";
import { validatePromoFields} from "@/models/PromoBuild/PromoModalRegistry";
import { BasePromoPayload } from "@/models/PromoBuild/PromoPayloads";
import { TempValues, FieldErrors } from "@/models/PromoBuild/PromoModalRegistry";
import { PromoButtonType } from "@/config/constants/promo-elements.ts";
import { useCategories } from "@/services/PurchasableServices";
import { useCreatePromo } from "@/services/PromoServices";
import { PromoInputSchema, PromoInput } from "@/models/Promo";
import { useFormToasts } from "@/hooks/use-form-toasts";

interface PromoItem {
    tipo: PromoButtonType;
    payload: BasePromoPayload;
}

export const usePromosManagement = () => {
    const { data: purchasables = [] } = usePurchasableMenu();
    const categories = useCategories();
    const create = useCreatePromo();
    const { showBusinessError, showSchemaError, showApiError, showSuccessToast } = useFormToasts();

    const [rules, setRules] = useState<PromoItem[]>([]);
    const [rewards, setRewards] = useState<PromoItem[]>([]);
    const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
    const [modalType, setModalType] = useState<"rule" | "reward" | null>(null);
    const [selectedButton, setSelectedButton] = useState<PromoButtonType | null>(null);
    const [tempValues, setTempValues] = useState<TempValues>({});
    const [errors, setErrors] = useState<FieldErrors>({});

    const [promoTitle, setPromoTitle] = useState<string>("");
    const [promoDescription, setPromoDescription] = useState<string>("");

    const validateBusinessRules = (): string | null => {
        if (promoTitle.trim() === "") {
            return "La promoción debe tener un título";
        }
        if (promoDescription.trim() === "") {
            return "La promoción debe tener una descripción";
        }
        if (rules.length === 0) {
            return "La promoción debe tener por lo menos una regla";
        }
        if (rewards.length === 0) {
            return "La promoción debe tener por lo menos un beneficio";
        }
        return null;
    };

    const handleChange = (field: string, value: string | number | null | undefined): void => {
        setTempValues(prev => ({ ...prev, [field]: value }));
        setErrors(prev => {
            const copy = { ...prev };
            delete copy[field];
            return copy;
        });
    };

    const openModal = (type: "rule" | "reward", label: PromoButtonType): void => {
        setSelectedButton(label);
        setModalType(type);
        setTempValues({});
        setErrors({});
        setIsModalOpen(true);
    };

    const closeModal = (): void => {
        setIsModalOpen(false);
        setSelectedButton(null);
        setTempValues({});
        setErrors({});
    };

    const buildPayload = (): BasePromoPayload | null => {
        if (!selectedButton) return null;
        const factoryFn = PromoFactoryMap[selectedButton];
        return factoryFn ? factoryFn(tempValues) : null;
    };

    const purchasableNameById = (id: number | null | undefined): string => {
        if (id == null) return "—";
        if (!Array.isArray(purchasables) || purchasables.length === 0) return `#${id}`;
        const found = (purchasables as Purchasable[]).find((p) => p.id === id);
        return found ? found.name : `#${id}`;
    };

    const purchasablePriceById = (id: number | null | undefined): number | null => {
        if (id == null) return null;
        if (!Array.isArray(purchasables) || purchasables.length === 0) return null;
        const found = (purchasables as Purchasable[]).find((p) => p.id === id);
        return found ? found.price : null;
    };

    const handleSave = (): void => {
        const validationErrors = validatePromoFields(selectedButton!, tempValues, categories);
        if (Object.keys(validationErrors).length > 0) {
            setErrors(validationErrors);
            return;
        }

        const payload = buildPayload();
        if (!payload || !selectedButton || !modalType) return;

        const newItem: PromoItem = { tipo: selectedButton, payload };
        if(modalType === "rule"){
            setRules(prev => [...prev, newItem])
        }else{
            setRewards(prev => [...prev, newItem]);
        }

        closeModal();
    };

    const handleValidate = (validationErrors: FieldErrors): void => {
        setErrors(validationErrors);
    };


    const buildPromoInput = (): { payload: PromoInput | null; errorMessage: string | null } => {
        const rawPayload = {
            name: promoTitle,
            description: promoDescription,
            conditions: rules.map((r) => r.payload),
            actions: rewards.map((r) => r.payload),
        };

        const result = PromoInputSchema.safeParse(rawPayload);
        if (result.success) {
            return { payload: result.data, errorMessage: null };
        }

        const first = result.error.issues[0];
        return { payload: null, errorMessage: first?.message ?? "Formato inválido de promo" };
    };

    const handleSendPromo = async (): Promise<void> => {
        const businessError = validateBusinessRules();
        if (businessError) {
            showBusinessError(businessError);
            return;
        }

        const { payload, errorMessage } = buildPromoInput();
        if (errorMessage) {
            showSchemaError(errorMessage);
            return;
        }

        await create.mutateAsync(payload!, {
            onSuccess: () => {
                showSuccessToast("Promoción creada correctamente", `Se añadió la promoción "${promoTitle}"`);

                setPromoTitle("");
                setPromoDescription("");
                setRules([]);
                setRewards([]);
            },
            onError: (error) => {
                showApiError(error, "Error al crear la promoción")
            }
        });
    };

    const buildPreviewJson = () => {
        return {
            name: promoTitle || "(sin título)",
            description: promoDescription || "(sin descripción)",
            conditions: rules.map((r) => r.payload),
            actions: rewards.map((r) => r.payload),
        };
    };

    return {
        rules, rewards, isModalOpen, selectedButton, tempValues, errors, promoTitle, promoDescription, categories, create,
        setPromoTitle, setPromoDescription, setRules, setRewards, handleChange, openModal, closeModal, handleSave,
        handleValidate, handleSendPromo, buildPreviewJson, purchasableNameById, purchasablePriceById
    };
}


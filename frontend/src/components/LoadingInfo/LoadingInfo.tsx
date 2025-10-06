import {Loader} from "@/components/ui/Loader";

type Props = {
    text: String;
}

export const LoadingInfo = ({text}: Props) => {
    return (
        <div className="flex flex-col items-center gap-4">
            <Loader size="lg"/>
            <p className="text-muted-foreground">{text}</p>
        </div>
    )
}

import { formatAdminNumber } from "../../utils/adminUtil";

interface Props {
  title: string;

  value: number;

  unit?: string;

  description?: string;
}

function AdminStatCard({ title, value, unit = "건", description }: Props) {
  return (
    <article className="flex flex-col h-full p-6 bg-white border border-gray-200 rounded-xl">
      <h2 className="text-sm font-medium text-gray-500">{title}</h2>

      <div className="flex items-baseline gap-1 mt-4">
        <span className="text-3xl font-bold text-primary">
          {formatAdminNumber(value)}
        </span>

        <span className="text-sm text-gray-500">{unit}</span>
      </div>

      {description && (
        <p className="pt-3 mt-auto text-xs text-gray-400">{description}</p>
      )}
    </article>
  );
}

export default AdminStatCard;

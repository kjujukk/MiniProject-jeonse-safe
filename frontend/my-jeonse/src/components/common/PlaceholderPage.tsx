interface PlaceholderPageProps {
  title: string;
  description: string;
}

function PlaceholderPage({ title, description }: PlaceholderPageProps) {
  return (
    <section className="px-6 py-12 mx-auto max-w-7xl">
      <h1 className="mb-4 text-3xl font-bold">{title}</h1>

      <p className="text-gray-600">{description}</p>

      <div className="p-12 mt-8 text-center border border-dashed rounded-lg bg-gray-50">
        <p className="text-gray-500">서비스 준비 중입니다.</p>
      </div>
    </section>
  );
}

export default PlaceholderPage;

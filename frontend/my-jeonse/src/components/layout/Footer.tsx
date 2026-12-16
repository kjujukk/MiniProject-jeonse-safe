function Footer() {
  return (
    <footer className="border-t bg-gray-50">
      <div className="px-6 py-8 mx-auto max-w-7xl">
        <h2 className="mb-2 font-bold text-gray-700">전세 안전 진단 서비스</h2>

        <p className="text-sm text-gray-500">
          공공데이터 기반 전세 계약 위험도 진단 서비스입니다.
        </p>

        <p className="mt-2 text-sm text-gray-500">
          본 서비스의 진단 결과는 참고용이며, 보증금 반환 및 계약의 안전성을
          보장하지 않습니다.
        </p>

        <p className="mt-4 text-xs text-gray-400">
          © {new Date().getFullYear()} 전세안전. All rights reserved.
        </p>
      </div>
    </footer>
  );
}

export default Footer;

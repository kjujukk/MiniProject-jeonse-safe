import { useState } from "react";
import type { FormEvent } from "react";

import { searchAddresses } from "../../api/addressApi";
import type { Address } from "../../types/address";

interface Props {
  onSelect: (address: Address) => void;
}

export default function AddressSearch({ onSelect }: Props) {
  const [keyword, setKeyword] = useState("");
  const [searchedKeyword, setSearchedKeyword] = useState("");
  const [addresses, setAddresses] = useState<Address[]>([]);

  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);
  const [error, setError] = useState("");

  const [selectedAddress, setSelectedAddress] = useState<Address | null>(null);

  // 주소 검색
  const handleSearch = async (searchKeyword: string, targetPage: number) => {
    if (!searchKeyword.trim()) {
      setError("주소를 입력해 주세요.");
      return;
    }

    setLoading(true);
    setError("");

    try {
      const result = await searchAddresses(
        searchKeyword.trim(),
        targetPage,
        10,
      );

      setAddresses(result.content);
      setPage(result.page);
      setTotalPages(result.totalPages);
      setSearchedKeyword(searchKeyword.trim());
      setSearched(true);
    } catch (err) {
      console.error(err);

      setAddresses([]);
      setTotalPages(0);
      setSearched(false);
      setError("주소 검색 중 오류가 발생했습니다.");
    } finally {
      setLoading(false);
    }
  };

  // 검색 버튼 및 엔터 입력
  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    handleSearch(keyword, 0);
  };

  // 주소 선택
  const handleSelect = (address: Address) => {
    setSelectedAddress(address);

    onSelect(address);
  };

  return (
    <section className="p-6 bg-white border rounded-xl">
      <h2 className="mb-2 text-xl font-bold">1. 주소 검색</h2>

      <p className="mb-4 text-sm text-gray-500">
        진단할 주택의 도로명주소 또는 지번주소를 입력해 주세요.
      </p>

      <form onSubmit={handleSubmit} className="flex gap-2">
        <input
          type="text"
          className="flex-1 input input-bordered"
          placeholder="예: 테헤란로 152, 역삼동 737"
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />

        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? "검색 중..." : "검색"}
        </button>
      </form>

      {error && <p className="mt-3 text-sm text-red-600">{error}</p>}

      {!loading && searched && addresses.length === 0 && (
        <p className="mt-4 text-gray-500">검색 결과가 없습니다.</p>
      )}

      {/* 주소 검색 결과 */}

      <div className="mt-4 space-y-2">
        {addresses.map((address) => (
          <button
            type="button"
            key={`${address.bdMgtSn}-${address.roadAddr}`}
            onClick={() => handleSelect(address)}
            className={`w-full rounded-lg border p-4 text-left
              hover:bg-gray-50
              ${
                selectedAddress?.bdMgtSn === address.bdMgtSn
                  ? "border-blue-500 bg-blue-50"
                  : "border-gray-200"
              }`}
          >
            <p className="font-semibold">{address.roadAddr}</p>

            <p className="mt-1 text-sm text-gray-500">{address.jibunAddr}</p>
          </button>
        ))}
      </div>

      {/* 페이지 이동 */}

      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-4 mt-4">
          <button
            type="button"
            className="btn btn-sm"
            disabled={loading || page === 0}
            onClick={() => handleSearch(searchedKeyword, page - 1)}
          >
            이전
          </button>

          <span className="text-sm">
            {page + 1} / {totalPages}
          </span>

          <button
            type="button"
            className="btn btn-sm"
            disabled={loading || page + 1 >= totalPages}
            onClick={() => handleSearch(searchedKeyword, page + 1)}
          >
            다음
          </button>
        </div>
      )}

      {/* 선택된 주소 */}

      {selectedAddress && (
        <div className="p-4 mt-5 rounded-lg bg-blue-50">
          <p className="text-sm font-semibold text-blue-700">선택된 주소</p>

          <p className="mt-1">{selectedAddress.roadAddr}</p>
        </div>
      )}
    </section>
  );
}

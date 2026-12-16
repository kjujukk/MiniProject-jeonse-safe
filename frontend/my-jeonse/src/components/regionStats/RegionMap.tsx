import { useEffect, useRef, useState } from "react";
import type { RegionOption } from "../../types/regionStats";

// 카카오 지도 SDK에서 사용하는 타입만 정의
interface KakaoLatLng {
  getLat(): number;
  getLng(): number;
}

interface KakaoMap {
  getCenter(): KakaoLatLng;
  setCenter(center: KakaoLatLng): void;
  relayout(): void;
}

interface KakaoMarker {
  setMap(map: KakaoMap | null): void;
}

interface GeocodeResult {
  x: string;
  y: string;
  address_name?: string;
  address?: {
    address_name?: string;
    b_code?: string;
  } | null;
}

interface KakaoMaps {
  load(callback: () => void): void;

  LatLng: new (lat: number, lng: number) => KakaoLatLng;

  Map: new (
    container: HTMLElement,
    options: { center: KakaoLatLng; level: number },
  ) => KakaoMap;

  Marker: new (options: {
    map: KakaoMap;
    position: KakaoLatLng;
    title: string;
  }) => KakaoMarker;

  services: {
    Status: { OK: string };

    Geocoder: new () => {
      addressSearch(
        address: string,
        callback: (results: GeocodeResult[], status: string) => void,
      ): void;
    };
  };
}

function getMaps(): KakaoMaps | undefined {
  return (window as Window & { kakao?: { maps?: KakaoMaps } }).kakao?.maps;
}

// 페이지 전환 및 StrictMode에서도 SDK를 중복 로드하지 않음
let sdkPromise: Promise<KakaoMaps> | undefined;

function loadMapSdk(): Promise<KakaoMaps> {
  if (sdkPromise) return sdkPromise;

  const key = (
    import.meta.env.VITE_KAKAO_MAP_KEY as string | undefined
  )?.trim();

  if (!key) {
    return Promise.reject(
      new Error("카카오 지도 JavaScript 키가 설정되지 않았습니다."),
    );
  }

  sdkPromise = new Promise<KakaoMaps>((resolve, reject) => {
    let script: HTMLScriptElement | undefined;
    let settled = false;

    const timer = window.setTimeout(() => {
      fail(
        "지도 연결 시간이 초과되었습니다. 키와 도메인 설정을 확인해 주세요.",
      );
    }, 15000);

    function fail(message: string) {
      if (settled) return;
      settled = true;
      window.clearTimeout(timer);
      script?.remove();
      reject(new Error(message));
    }

    function initialize() {
      const maps = getMaps();

      if (!maps?.load) {
        fail("카카오 지도 SDK를 사용할 수 없습니다.");
        return;
      }

      try {
        maps.load(() => {
          if (settled) return;
          if (!maps.Map || !maps.services?.Geocoder) {
            fail("카카오 지도 서비스 초기화에 실패했습니다.");
            return;
          }

          settled = true;
          window.clearTimeout(timer);
          resolve(maps);
        });
      } catch {
        fail("카카오 지도 초기화에 실패했습니다.");
      }
    }

    if (getMaps()?.load) {
      initialize();
      return;
    }

    script = document.createElement("script");
    script.async = true;
    script.src =
      "https://dapi.kakao.com/v2/maps/sdk.js?appkey=" +
      encodeURIComponent(key) +
      "&autoload=false&libraries=services";
    script.onload = initialize;
    script.onerror = () => fail("카카오 지도를 불러오지 못했습니다.");
    document.head.appendChild(script);
  }).catch((error: unknown) => {
    sdkPromise = undefined;
    throw error;
  });

  return sdkPromise;
}

interface Props {
  region: RegionOption;
}

type MapStatus = "LOADING" | "READY" | "ERROR";

function RegionMap({ region }: Props) {
  const containerRef = useRef<HTMLDivElement>(null);

  const [status, setStatus] = useState<MapStatus>("LOADING");
  const [message, setMessage] = useState("");
  const [retry, setRetry] = useState(0);

  const name = region.fullNm;
  const fullCd = region.fullCd;

  useEffect(() => {
    const container = containerRef.current;
    if (!container) return;

    let active = true;
    let marker: KakaoMarker | undefined;
    let resizeObserver: ResizeObserver | undefined;
    let geocodeTimer: number | undefined;

    setStatus("LOADING");
    setMessage("");

    function showError(errorMessage: string) {
      if (!active) return;
      setStatus("ERROR");
      setMessage(errorMessage);
    }

    loadMapSdk()
      .then((maps) => {
        if (!active) return;

        const geocoder = new maps.services.Geocoder();

        geocodeTimer = window.setTimeout(() => {
          if (!active) return;
          active = false;
          setStatus("ERROR");
          setMessage("지역 위치를 확인하는 시간이 초과되었습니다.");
        }, 10000);

        geocoder.addressSearch(name, (results, resultStatus) => {
          if (!active) return;
          window.clearTimeout(geocodeTimer);

          if (resultStatus !== maps.services.Status.OK) {
            showError("선택한 지역의 위치를 확인하지 못했습니다.");
            return;
          }

          // 다른 지역을 잘못 표시하지 않도록 법정동코드 또는 정확한 명칭 확인
          const normalized = name.replace(/\s+/g, "");
          const matched = results.find(
            (result) =>
              result.address?.b_code === fullCd ||
              (!result.address?.b_code &&
                (
                  result.address_name ??
                  result.address?.address_name ??
                  ""
                ).replace(/\s+/g, "") === normalized),
          );

          if (!matched) {
            showError("선택한 법정동과 일치하는 위치를 확인하지 못했습니다.");
            return;
          }

          const lat = Number(matched.y);
          const lng = Number(matched.x);

          if (
            !matched.x ||
            !matched.y ||
            !Number.isFinite(lat) ||
            !Number.isFinite(lng) ||
            lat < -90 ||
            lat > 90 ||
            lng < -180 ||
            lng > 180
          ) {
            showError("올바른 지역 좌표를 확인하지 못했습니다.");
            return;
          }

          try {
            const position = new maps.LatLng(lat, lng);

            const map = new maps.Map(container, {
              center: position,
              level: 4,
            });

            marker = new maps.Marker({
              map,
              position,
              title: name,
            });

            if (typeof ResizeObserver !== "undefined") {
              resizeObserver = new ResizeObserver(() => {
                if (!active) return;
                const center = map.getCenter();
                map.relayout();
                map.setCenter(center);
              });

              resizeObserver.observe(container);
            }

            setStatus("READY");
          } catch {
            showError("지도 화면을 표시하지 못했습니다.");
          }
        });
      })
      .catch((error: unknown) => {
        if (geocodeTimer !== undefined) window.clearTimeout(geocodeTimer);
        showError(
          error instanceof Error
            ? error.message
            : "지도를 불러오지 못했습니다.",
        );
      });

    return () => {
      active = false;
      if (geocodeTimer !== undefined) window.clearTimeout(geocodeTimer);
      resizeObserver?.disconnect();
      marker?.setMap(null);
      container.replaceChildren();
    };
  }, [name, fullCd, retry]);

  return (
    <section className="min-w-0 p-5 mb-6 bg-white border rounded-xl sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
        <div>
          <h2 className="text-xl font-bold">지역 위치</h2>
          <p className="mt-1 text-sm text-gray-500">{name}</p>
        </div>

        <a
          href={"https://map.kakao.com/link/search/" + encodeURIComponent(name)}
          target="_blank"
          rel="noopener noreferrer"
          className="btn btn-outline btn-primary btn-sm"
        >
          카카오맵에서 보기 ↗
        </a>
      </div>

      <div className="relative w-full overflow-hidden bg-gray-100 rounded-lg">
        <div
          ref={containerRef}
          className="w-full h-[300px] sm:h-[380px]"
          aria-label={name + " 지역 지도"}
          aria-hidden={status !== "READY"}
        />

        {status !== "READY" && (
          <div className="absolute inset-0 z-10 flex flex-col items-center justify-center gap-3 p-6 text-center bg-gray-50">
            {status === "LOADING" ? (
              <>
                <span className="loading loading-spinner text-primary" />
                <p role="status" className="text-sm text-gray-500">
                  지역 지도를 불러오는 중입니다.
                </p>
              </>
            ) : (
              <>
                <p role="alert" className="text-sm font-medium text-gray-700">
                  {message}
                </p>
                <button
                  type="button"
                  className="btn btn-outline btn-primary btn-sm"
                  onClick={() => setRetry((previous) => previous + 1)}
                >
                  다시 불러오기
                </button>
              </>
            )}
          </div>
        )}
      </div>

      <p className="mt-3 text-xs leading-relaxed text-gray-500">
        마커는 선택한 법정동의 검색 위치이며, 개별 건물 또는 위험지역을 뜻하지
        않습니다.
      </p>
    </section>
  );
}

export default RegionMap;

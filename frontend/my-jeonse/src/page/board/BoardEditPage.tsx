import { useState, useEffect } from "react";

import { Link, useParams, useNavigate } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import BoardForm from "../../components/board/BoardForm";

import { getBoardDetail, updateBoard } from "../../api/boardApi";

import { getApiErrorMessage } from "../../utils/apiError";

import type { BoardDetail, BoardRequest } from "../../types/board";

// =====================================
// 게시글 수정 페이지
// =====================================

function BoardEditPage() {
  const { boardId } = useParams<{
    boardId: string;
  }>();

  const navigate = useNavigate();

  const { member, isAuthenticated, isLoading: authLoading } = useAuth();

  const id = Number(boardId);

  // =====================================
  // 상태 관리
  // =====================================

  const [board, setBoard] = useState<BoardDetail | null>(null);

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  // =====================================
  // 기존 게시글 조회
  // =====================================

  useEffect(() => {
    if (authLoading) {
      return;
    }

    let active = true;

    setBoard(null);

    setError("");

    setLoading(true);

    if (!isAuthenticated) {
      setError("로그인이 필요한 서비스입니다.");

      setLoading(false);

      return;
    }

    if (!Number.isSafeInteger(id) || id <= 0) {
      setError("올바르지 않은 게시글 번호입니다.");

      setLoading(false);

      return;
    }

    const loadBoard = async () => {
      try {
        const response = await getBoardDetail(id);

        if (!active) {
          return;
        }

        // 작성자 권한 확인
        if (!response.isOwner) {
          setError("본인이 작성한 게시글만 수정할 수 있습니다.");

          return;
        }

        setBoard(response);
      } catch (error) {
        if (active) {
          setError(
            getApiErrorMessage(error, "게시글 정보를 불러오지 못했습니다."),
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };

    void loadBoard();

    return () => {
      active = false;
    };
  }, [id, member, isAuthenticated, authLoading]);

  // =====================================
  // 게시글 수정
  // =====================================

  const handleSubmit = async (request: BoardRequest) => {
    if (!board || !board.isOwner || !isAuthenticated) {
      throw new Error("게시글 수정 권한이 없습니다.");
    }

    await updateBoard(board.boardId, request);

    navigate("/board", {
      replace: true,
      state: {
        message: "게시글이 수정되었습니다.",
      },
    });
  };

  // =====================================
  // 수정 취소
  // =====================================

  const handleCancel = () => {
    navigate(`/board/${id}`);
  };

  // =====================================
  // 로딩 화면
  // =====================================

  if (loading || authLoading) {
    return (
      <section className="max-w-5xl px-6 py-12 mx-auto">
        <div className="flex flex-col items-center gap-4 py-24">
          <span className="loading loading-spinner loading-lg text-primary" />

          <p className="text-sm text-gray-500">
            게시글 정보를 불러오는 중입니다.
          </p>
        </div>
      </section>
    );
  }

  // =====================================
  // 오류 및 권한 제한
  // =====================================

  if (error || !board || !board.isOwner || !isAuthenticated) {
    return (
      <section className="max-w-5xl px-6 py-12 mx-auto">
        <div className="p-8 bg-white border rounded-xl">
          <div className="mb-6 alert alert-error" role="alert">
            <span>{error || "게시글 수정 권한이 없습니다."}</span>
          </div>

          <div className="flex justify-center gap-3">
            <Link to="/board" className="btn btn-outline">
              목록으로
            </Link>

            {Number.isSafeInteger(id) && id > 0 && (
              <Link to={`/board/${id}`} className="btn btn-primary">
                게시글 보기
              </Link>
            )}
          </div>
        </div>
      </section>
    );
  }

  // =====================================
  // 기존 게시글 입력값
  // =====================================

  const initialValues: BoardRequest = {
    category: board.category,
    title: board.title,
    content: board.content,
  };

  return (
    <section className="max-w-5xl px-6 py-12 mx-auto sm:px-10">
      <header className="mb-8">
        <h1 className="mb-3 text-3xl font-bold">게시글 수정</h1>

        <p className="leading-relaxed text-gray-500">
          작성한 게시글의 내용을 수정할 수 있습니다.
        </p>
      </header>

      <BoardForm
        key={board.boardId}
        initialValues={initialValues}
        submitLabel="수정하기"
        onSubmit={handleSubmit}
        onCancel={handleCancel}
      />
    </section>
  );
}

export default BoardEditPage;

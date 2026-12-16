import { useNavigate } from "react-router-dom";

import BoardForm from "../../components/board/BoardForm";

import { createBoard } from "../../api/boardApi";

import type { BoardRequest } from "../../types/board";

// =====================================
// 게시글 작성 페이지
// =====================================

function BoardWritePage() {
  const navigate = useNavigate();

  // =====================================
  // 게시글 등록
  // =====================================

  const handleSubmit = async (request: BoardRequest) => {
    await createBoard(request);

    navigate("/board", {
      replace: true,
      state: {
        message: "게시글이 등록되었습니다.",
      },
    });
  };

  // =====================================
  // 작성 취소
  // =====================================

  const handleCancel = () => {
    navigate("/board");
  };

  return (
    <section className="max-w-5xl px-6 py-12 mx-auto sm:px-10">
      <header className="mb-8">
        <h1 className="mb-3 text-3xl font-bold">게시글 작성</h1>

        <p className="leading-relaxed text-gray-500">
          전세 계약에 관한 경험과 정보를 공유해 보세요.
        </p>
      </header>

      <BoardForm
        submitLabel="등록하기"
        onSubmit={handleSubmit}
        onCancel={handleCancel}
      />
    </section>
  );
}

export default BoardWritePage;

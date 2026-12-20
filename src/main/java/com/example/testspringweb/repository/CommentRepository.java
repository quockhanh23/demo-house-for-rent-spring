package com.example.testspringweb.repository;

import com.example.testspringweb.models.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // Bỏ qua bình luận đã xóa (status = INACTIVE); bản ghi cũ có status null vẫn hiển thị
    @Query(value = "select * from comment where id_house = :houseId and (status is null or status <> 'INACTIVE') order by created_at desc, id desc",
            countQuery = "select count(*) from comment where id_house = :houseId and (status is null or status <> 'INACTIVE')",
            nativeQuery = true)
    Page<Comment> getAllCommentByHouseId(Long houseId, Pageable pageable);
}

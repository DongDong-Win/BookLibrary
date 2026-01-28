package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {
    @Select("SELECT r.*, b.title as bookTitle, b.author as bookAuthor, u.username as username " +
            "FROM borrow_record r " +
            "LEFT JOIN book b ON r.book_id = b.id " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.user_id = #{userId} ORDER BY r.borrow_time DESC")
    List<Map<String, Object>> selectMyRecords(Long userId);

    @Select("SELECT r.*, b.title as bookTitle, b.author as bookAuthor, u.username as username " +
            "FROM borrow_record r " +
            "LEFT JOIN book b ON r.book_id = b.id " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "ORDER BY r.borrow_time DESC")
    List<Map<String, Object>> selectAllRecords();
}

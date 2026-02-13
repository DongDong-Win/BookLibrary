package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;
@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {
        //查询用户自己的借阅记录
    @Select("SELECT r.*, b.title as bookTitle, b.author as bookAuthor, u.username as username " +
            "FROM borrow_record r " +
            "LEFT JOIN book b ON r.book_id = b.id " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.user_id = #{userId} ORDER BY r.borrow_time DESC")
    List<Map<String, Object>> selectMyRecords(Long userId);
        //查询所有借阅记录（管理员）
    @Select("SELECT r.*, b.title as bookTitle, b.author as bookAuthor, u.username as username " +
            "FROM borrow_record r " +
            "LEFT JOIN book b ON r.book_id = b.id " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE 1=1 " +
            "AND (#{status} IS NULL OR r.status = #{status}) " +
            "AND (#{keyword} IS NULL OR #{keyword} = '' OR b.title LIKE CONCAT('%', #{keyword}, '%') OR u.username LIKE CONCAT('%', #{keyword}, '%')) " +
            "AND (#{startDate} IS NULL OR #{startDate} = '' OR DATE(r.borrow_time) >= DATE(#{startDate})) " +
            "AND (#{endDate} IS NULL OR #{endDate} = '' OR DATE(r.borrow_time) <= DATE(#{endDate})) " +
            "AND (#{overdue} IS NULL OR #{overdue} = false OR (r.status = 0 AND DATE(r.borrow_time) < DATE_SUB(CURDATE(), INTERVAL 30 DAY))) " +
            "ORDER BY r.borrow_time DESC")
    List<Map<String, Object>> selectAllRecords(@Param("status") Integer status,
                                              @Param("keyword") String keyword,
                                              @Param("startDate") String startDate,
                                              @Param("endDate") String endDate,
                                              @Param("overdue") Boolean overdue);
}

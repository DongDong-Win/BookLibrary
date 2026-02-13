package com.library.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.BorrowRecord;

import java.util.List;
import java.util.Map;

public interface BorrowService extends IService<BorrowRecord> {
    void borrowBook(Long userId, Long bookId);

    void returnBook(Long recordId, Long currentUserId, String role);

    List<Map<String, Object>> getMyRecords(Long userId);

    List<Map<String, Object>> getAllRecords(Integer status, String keyword, String startDate, String endDate, Boolean overdue);
}

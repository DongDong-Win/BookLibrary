package com.library.controller;

import com.library.common.Result;
import com.library.service.BorrowService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    // 借阅图书
    @PostMapping("/{bookId}")
    public Result<String> borrowBook(@PathVariable Long bookId) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        borrowService.borrowBook(userId, bookId);
        return Result.success("借阅成功");
    }

    @PostMapping("/return/{recordId}")
    public Result<String> returnBook(@PathVariable Long recordId) {
        Long currentUserId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        String role = SecurityContextHolder.getContext().getAuthentication().getAuthorities().iterator().next().getAuthority();
        borrowService.returnBook(recordId, currentUserId, role);
        return Result.success("归还成功");
    }

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> myRecords() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        return Result.success(borrowService.getMyRecords(userId));
    }

    @GetMapping("/all")
    public Result<List<Map<String, Object>>> allRecords(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Boolean overdue) {
        return Result.success(borrowService.getAllRecords(status, keyword, startDate, endDate, overdue));
    }
}

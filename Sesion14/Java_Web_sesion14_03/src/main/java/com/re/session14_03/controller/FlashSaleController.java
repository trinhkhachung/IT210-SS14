package com.re.session14_03.controller;

import com.re.session14_03.service.FlashSaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    @PostMapping("/flash-sale/buy")
    public String handleBuyNow(@RequestParam Long userId, @RequestParam Long productId, RedirectAttributes ra) {
        try {
            flashSaleService.buyNow(userId, productId, 1);
            ra.addFlashAttribute("message", "Chúc mừng! Bạn đã săn được iPhone 15.");
        } catch (org.springframework.dao.PessimisticLockingFailureException e) {
            // Trường hợp hàng đợi quá dài dẫn đến Timeout
            ra.addFlashAttribute("error", "Hệ thống đang quá tải, vui lòng thử lại sau!");
        } catch (Exception e) {
            // Lỗi hết hàng hoặc lỗi khác
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/result";
    }
}
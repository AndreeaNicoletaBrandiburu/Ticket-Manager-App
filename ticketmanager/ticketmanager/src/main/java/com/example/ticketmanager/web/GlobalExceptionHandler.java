package com.example.ticketmanager.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(IllegalStateException.class)
  public String handleIllegal(IllegalStateException ex, RedirectAttributes ra) {
    ra.addFlashAttribute("toastError",
        ex.getMessage() != null ? ex.getMessage() : "Action not allowed.");
    return "redirect:/tickets";
  }

  @ExceptionHandler(NoSuchElementException.class)
  public String handleNotFound(NoSuchElementException ex, RedirectAttributes ra) {
    ra.addFlashAttribute("toastError", "Resource not found.");
    return "redirect:/tickets";
  }

  @ExceptionHandler(Exception.class)
  public String handleGeneric(Exception ex, RedirectAttributes ra) {
    ra.addFlashAttribute("toastError", "Unexpected error. Please try again.");
    return "redirect:/tickets";
  }
}

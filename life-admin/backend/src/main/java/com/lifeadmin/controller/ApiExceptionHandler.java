package com.lifeadmin.controller;
import com.lifeadmin.service.ItemService;
import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(ItemService.NotFound.class) public ResponseEntity<Map<String,Object>> nf(RuntimeException e){ return body(404, e.getMessage()); }
  @ExceptionHandler(ItemService.BadInput.class) public ResponseEntity<Map<String,Object>> bad(RuntimeException e){ return body(400, e.getMessage()); }
  @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<Map<String,Object>> invalid(MethodArgumentNotValidException e){
    List<String> m = e.getBindingResult().getFieldErrors().stream().map(f -> f.getField() + " " + f.getDefaultMessage()).toList();
    return body(400, String.join("; ", m)); }
  private ResponseEntity<Map<String,Object>> body(int s, String m){ return ResponseEntity.status(s).body(Map.of("status", s, "message", m)); }
}

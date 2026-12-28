package com.wtn.employee;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@FeignClient(name="department-service") public interface DepartmentClient {
 @GetMapping("/departments/{id}") Map<String,Object> get(@PathVariable("id") Long id,@RequestHeader("Authorization") String authorization);
}

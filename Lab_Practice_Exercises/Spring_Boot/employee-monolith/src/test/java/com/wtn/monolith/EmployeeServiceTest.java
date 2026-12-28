package com.wtn.monolith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class EmployeeServiceTest {
 @Mock EmployeeRepository repo;@InjectMocks EmployeeService service;
 @Test void create(){Employee e=new Employee();when(repo.save(e)).thenReturn(e);assertSame(e,service.create(e));verify(repo).save(e);}
 @Test void retrieve(){Employee e=new Employee();when(repo.findById(1L)).thenReturn(Optional.of(e));assertSame(e,service.get(1L));}
 @Test void missing(){assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.get(1L));}
 @Test void delete(){Employee e=new Employee();when(repo.findById(1L)).thenReturn(Optional.of(e));service.delete(1L);verify(repo).delete(e);}
}

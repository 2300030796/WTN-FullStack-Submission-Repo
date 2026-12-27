package com.wtn.testing;

import com.wtn.testing.entity.Student;
import com.wtn.testing.exception.StudentNotFoundException;
import com.wtn.testing.repository.StudentRepository;
import com.wtn.testing.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceMockitoTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void testCreateStudent() {
        Student input = new Student(null, "Aarav Sharma", "CSE", "aarav@wtn.edu", 88.5);
        Student saved = new Student(1L, "Aarav Sharma", "CSE", "aarav@wtn.edu", 88.5);
        when(studentRepository.save(input)).thenReturn(saved);

        Student result = studentService.createStudent(input);

        assertNotNull(result.getStudentId());
        assertEquals("Aarav Sharma", result.getStudentName());
        verify(studentRepository, times(1)).save(input);
    }

    @Test
    void testGetStudentById_Found() {
        Student student = new Student(1L, "Priya Nair", "ECE", "priya@wtn.edu", 92.0);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student found = studentService.getStudentById(1L);

        assertEquals("Priya Nair", found.getStudentName());
        assertEquals(92.0, found.getMarks());
        verify(studentRepository).findById(1L);
    }

    @Test
    void testGetStudentById_NotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        StudentNotFoundException ex = assertThrows(
                StudentNotFoundException.class,
                () -> studentService.getStudentById(99L)
        );
        assertTrue(ex.getMessage().contains("99"));
        verify(studentRepository).findById(99L);
    }

    @Test
    void testGetAllStudents() {
        when(studentRepository.findAll()).thenReturn(List.of(
                new Student(1L, "Aarav", "CSE", "a@wtn.edu", 85.0),
                new Student(2L, "Priya", "ECE", "p@wtn.edu", 91.0)
        ));

        List<Student> students = studentService.getAllStudents();
        assertEquals(2, students.size());
        verify(studentRepository).findAll();
    }

    @Test
    void testDeleteStudent_Success() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        doNothing().when(studentRepository).deleteById(1L);

        assertDoesNotThrow(() -> studentService.deleteStudent(1L));
        verify(studentRepository).existsById(1L);
        verify(studentRepository).deleteById(1L);
    }

    @Test
    void testDeleteStudent_NotFound() {
        when(studentRepository.existsById(404L)).thenReturn(false);

        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(404L));
        verify(studentRepository, never()).deleteById(anyLong());
    }
}

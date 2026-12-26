package com.example.demo.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.client.AssignmentClient;
import com.example.demo.client.EnrollmentClient;
import com.example.demo.client.StudentClient;
import com.example.demo.dao.ResultRepository;
import com.example.demo.dto.AssignmentDto;
import com.example.demo.dto.EnrollmentDto;
import com.example.demo.dto.StudentDto;
import com.example.demo.model.Result;

import feign.FeignException;

@RequestMapping("/results")
@RestController
public class ResultController {
private final ResultRepository resultRepository;
private final StudentClient studentClient;
private final AssignmentClient assignmentClient;
private final EnrollmentClient enrollmentClient;


public ResultController(ResultRepository resultRepository, StudentClient studentClient,
		AssignmentClient assignmentClient, EnrollmentClient enrollmentClient) {

	this.resultRepository = resultRepository;
	this.studentClient = studentClient;
	this.assignmentClient = assignmentClient;
	this.enrollmentClient = enrollmentClient;
}
@PostMapping
public ResponseEntity<?> addResult(@RequestBody Result result)
{
	// Check Student
	int student=result.getStudentId();
	try {
	StudentDto studentDto=studentClient.findStudentById(student);
	}
	catch(FeignException.NotFound e)
	{
	return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body("Error : studentId Not Found  => "+student);
	}
	
	//Check Assignment
	int assignment=result.getAssignmentId();
	try {
	AssignmentDto assignmentDto=assignmentClient.findAssignmentById(assignment);
	}
	catch(FeignException.NotFound e)
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body("Error : AssignmentId Not Found => "+assignment);
	}
	//Check Enrollment
	int enrollment=result.getEnrollmentId();
	try {
	EnrollmentDto enrollmentDto=enrollmentClient.findEnrollmentById(enrollment);
	}
	catch(FeignException.NotFound e)
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body("Error : EnrollmentId Not Found => "+enrollment);
	}
	
	result.setResultDate(LocalDate.now());
	Result result1=resultRepository.save(result);
return new ResponseEntity<>(result1,HttpStatus.CREATED);	
}
@GetMapping
public ResponseEntity<List<Result>> findAllResult()
{
	List<Result> list=resultRepository.findAll();
	return ResponseEntity.ok(list);
}

@GetMapping("/{id}")
public ResponseEntity<Result> findResultById(@PathVariable("id") int id)
{
	Result result=resultRepository.findById(id).orElse(null);	
	if(result==null)
	{
		return ResponseEntity.notFound().build();
	}
return ResponseEntity.ok(result);
}
@PutMapping("/{id}")
public ResponseEntity<?> UpdateResult(@PathVariable("id")int id,@RequestBody Result result)
{
	if(resultRepository.existsById(id))
	{
	// Check Student
		int student=result.getStudentId();
		try {
		StudentDto studentDto=studentClient.findStudentById(student);
		}
		catch(FeignException.NotFound e)
		{
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body("Error : studentId Not Found  => "+student);
		}
		
		//Check Assignment
		int assignment=result.getAssignmentId();
		try {
		AssignmentDto assignmentDto=assignmentClient.findAssignmentById(assignment);
		}
		catch(FeignException.NotFound e)
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body("Error : AssignmentId Not Found => "+assignment);
		}
		//Check Enrollment
		int enrollment=result.getEnrollmentId();
		try {
		EnrollmentDto enrollmentDto=enrollmentClient.findEnrollmentById(enrollment);
		}
		catch(FeignException.NotFound e)
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body("Error : EnrollmentId Not Found => "+enrollment);
		}
		result.setId(id);
		result.setResultDate(LocalDate.now());
		
	Result result1=resultRepository.save(result);	
	return ResponseEntity.ok(result1);
	}
	else
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body("Error : Result Id Not Found => "+id);
	
	}

	}
@DeleteMapping("/{id}")
public ResponseEntity<Result> DeleteById(@PathVariable("id") int id)
{
	if(resultRepository.existsById(id))
	{
		resultRepository.deleteById(id);	
		return ResponseEntity.noContent().build();
	}

return ResponseEntity.notFound().build();	
}
}

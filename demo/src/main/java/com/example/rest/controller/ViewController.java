package com.example.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.rest.model.Employee;
import com.example.rest.services.service;

@Controller
public class ViewController {

    @Autowired
    private service employeeService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/employee/save")
    public String saveEmployee(
            @RequestParam(required = false) String id,
            @RequestParam String name,
            @RequestParam String dept,
            @RequestParam double salary) {
        Employee employee = new Employee();
        if (id != null && !id.isEmpty()) {
            try {
                long parsed = Long.parseLong(id);
                employee.setId(parsed);
            } catch (NumberFormatException ignored) {
                // ignore invalid id and let DB generate one
            }
        }
        employee.setName(name);
        employee.setDept(dept);
        employee.setSalary(salary);
        Employee savedEmployee = employeeService.saveEmployee(employee);
        if (savedEmployee != null && savedEmployee.getId() != null) {
            return "redirect:/employee-success?id=" + savedEmployee.getId();
        }
        return "redirect:/employees";
    }

    @GetMapping("/employee-success")
    public String showSaved(@RequestParam Long id, Model model) {
        Employee employee = employeeService.getEmployee(id);
        model.addAttribute("submittedData", employee);
        return "success";
    }

    @GetMapping({"/employee-view", "/employee/view"})
    public String viewEmployee(@RequestParam Long id, Model model) {
        Employee employee = employeeService.getEmployee(id);
        if (employee == null) {
            model.addAttribute("errorMessage", "Employee not found.");
        }
        model.addAttribute("employee", employee);
        return "employee";
    }

    @GetMapping("/employees")
    public String listEmployees(Model model) {
        List<Employee> employees = employeeService.getEmployees();
        model.addAttribute("employees", employees);
        return "employees";
    }

    @PostMapping("/api/employees")
    @ResponseBody
    public ResponseEntity<Employee> createEmployeeApi(@RequestBody Employee employee) {
        Employee savedEmployee = employeeService.saveEmployee(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEmployee);
    }
}

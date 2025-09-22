package com.klu;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/api/exam")
@CrossOrigin(origins = "*")
public class ExamController {

    private final QuestionRepository repo;
    private final ResultRepository resultRepo;

    public ExamController(QuestionRepository repo, ResultRepository resultRepo) {
        this.repo = repo;
        this.resultRepo = resultRepo;
    }

    // Add question
    @PostMapping("/add")
    public Question addQuestion(@RequestBody Question q) {
        return repo.save(q);
    }

    // Get all questions
    @GetMapping("/questions")
    public List<Question> getQuestions() {
        return repo.findAll();
    }

    @PostMapping("/submit")
    public Result submit(@RequestBody Map<String,Object> data) {
        String username = (String) data.get("username");
        Map<String,String> answers = (Map<String,String>) data.get("answers"); // keys are Strings from JSON
        int timeTaken = (int) data.get("timeTaken");

        List<Question> allQuestions = repo.findAll();
        int totalQuestions = allQuestions.size();
        int attempted = answers.size();
        int correctAnswers = 0;

        for (Question q : allQuestions) {
            String ans = answers.get(String.valueOf(q.getId())); // convert key to String
            if (q.getAnswer().equals(ans)) {
                correctAnswers++;
            }
        }

        int percentage = (int) Math.round(((double) correctAnswers / totalQuestions) * 100);

        Result r = new Result();
        r.setUsername(username);
        r.setAttempted(attempted);
        r.setTotalQuestions(totalQuestions);
        r.setCorrectAnswers(correctAnswers);
        r.setPercentage(percentage);
        r.setTimeTaken(timeTaken);
        r.setDate(LocalDateTime.now());

        resultRepo.save(r);

        return r; // return full Result object
    }


    // Delete question
    @DeleteMapping("/delete/{id}")
    public Map<String, String> deleteQuestion(@PathVariable int id) {
        Map<String, String> response = new HashMap<>();
        if (repo.existsById(id)) {
            repo.deleteById(id);
            response.put("message", "Question deleted successfully");
        } else {
            response.put("message", "Question not found");
        }
        return response;
    }

    // Update question
    @PutMapping("/update/{id}")
    public Map<String, String> updateQuestion(@PathVariable int id, @RequestBody Question updatedQ) {
        Map<String, String> response = new HashMap<>();
        if (repo.existsById(id)) {
            updatedQ.setId(id); // keep same id
            repo.save(updatedQ);
            response.put("message", "Question updated successfully");
        } else {
            response.put("message", "Question not found");
        }
        return response;
    }

    // Get all results (for admin)
    @GetMapping("/results")
    public List<Result> getResults() {
        return resultRepo.findAll();
    }

    // Optional: get results for a particular user
    @GetMapping("/results/{username}")
    public List<Result> getUserResults(@PathVariable String username) {
        return resultRepo.findByUsername(username);
    }
}

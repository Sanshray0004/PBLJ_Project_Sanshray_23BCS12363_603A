package com.quizapp.controller;

import com.quizapp.model.Question;
import com.quizapp.model.Quiz;
import com.quizapp.repository.QuestionRepository;
import com.quizapp.repository.QuizRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    // 🟩 1. Show all available quizzes
    @GetMapping("/quizzes")
    public String showAvailableQuizzes(Model model) {
        model.addAttribute("quizzes", quizRepository.findAll());
        return "student-quizzes"; // this should be your template file name
    }

    // 🟩 2. Start a selected quiz
    @GetMapping("/take/{id}")
    public String takeQuiz(@PathVariable Long id, Model model) {
        Quiz quiz = quizRepository.findById(id).orElse(null);
        if (quiz == null) {
            model.addAttribute("error", "Quiz not found");
            return "error";
        }

        List<Question> questions = questionRepository.findByQuiz(quiz);
        Collections.shuffle(questions); // randomize questions

        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        return "take-quiz"; // template name
    }

    // 🟩 3. Submit quiz answers and show result
    @PostMapping("/submit")
    public String submitQuiz(@RequestParam Long quizId,
                             @RequestParam String studentName,
                             HttpServletRequest request,
                             Model model) {

        Quiz quiz = quizRepository.findById(quizId).orElse(null);
        if (quiz == null) {
            model.addAttribute("error", "Quiz not found");
            return "error";
        }

        List<Question> questions = questionRepository.findByQuiz(quiz);
        int score = 0;
        List<Map<String, Object>> results = new ArrayList<>();

        for (Question q : questions) {
            String answer = request.getParameter("question_" + q.getId());
            boolean correct = q.getCorrectAnswer().equalsIgnoreCase(answer != null ? answer.trim() : "");

            Map<String, Object> r = new HashMap<>();
            r.put("questionText", q.getQuestionText());
            r.put("givenAnswer", answer == null ? "Not answered" : answer);
            r.put("correctAnswer", q.getCorrectAnswer());
            r.put("correct", correct);

            results.add(r);

            if (correct) score++;
        }

        model.addAttribute("studentName", studentName);
        model.addAttribute("results", results);
        model.addAttribute("score", score);
        model.addAttribute("total", questions.size());

        return "quiz-result";
    }
}

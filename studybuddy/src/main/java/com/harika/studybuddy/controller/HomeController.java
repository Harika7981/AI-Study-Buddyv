package com.harika.studybuddy.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.util.ArrayList;
import java.util.List;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("pdfFile") MultipartFile file,
                             Model model) {

        try {

            PDDocument document = Loader.loadPDF(file.getBytes());

            PDFTextStripper stripper = new PDFTextStripper();

            String text = stripper.getText(document);

            document.close();

            String[] sentences = text.split("\\.");

            StringBuilder summaryBuilder = new StringBuilder();

            for (int i = 0; i < Math.min(3, sentences.length); i++) {
                summaryBuilder.append(sentences[i]).append(". ");
            }

            String summary = summaryBuilder.toString();

            model.addAttribute("summary", summary);

            return "result";

        } catch (Exception e) {

            model.addAttribute("summary",
                    "Error reading PDF: " + e.getMessage());

            return "result";
        }
    }

    @PostMapping("/quiz")
    public String generateQuiz(@RequestParam String summary,
                               Model model) {

        String[] words = summary.split("\\s+");

        List<String> questions = new ArrayList<>();

        String word1 = words.length > 5 ? words[5] : "topic";
        String word2 = words.length > 10 ? words[10] : "concept";
        String word3 = words.length > 15 ? words[15] : "idea";

        questions.add(
                "Q1. What does \"" + word1 + "\" refer to?\n" +
                "A) Option A\n" +
                "B) Option B\n" +
                "C) Option C\n" +
                "D) Option D"
        );

        questions.add(
                "Q2. Which statement best describes \"" + word2 + "\"?\n" +
                "A) Statement A\n" +
                "B) Statement B\n" +
                "C) Statement C\n" +
                "D) Statement D"
        );

        questions.add(
                "Q3. Why is \"" + word3 + "\" important?\n" +
                "A) Reason A\n" +
                "B) Reason B\n" +
                "C) Reason C\n" +
                "D) Reason D"
        );

        model.addAttribute("questions", questions);

        return "quiz";
    }
}
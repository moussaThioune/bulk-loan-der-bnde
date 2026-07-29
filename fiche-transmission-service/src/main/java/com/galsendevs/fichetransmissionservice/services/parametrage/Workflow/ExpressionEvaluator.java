package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow;

import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ExpressionEvaluator {
    private final ExpressionParser parser = new SpelExpressionParser();

    public boolean evalBoolean(String expr, Map<String, Object> vars) {
        if (expr == null || expr.isBlank()) return false;

        String spel = expr.trim();

        // Si expression BPMN complète : ${...}
        if (spel.startsWith("${") && spel.endsWith("}")) {
            spel = spel.substring(2, spel.length() - 1).trim();
        }

        // Convertir les variables connues en variables SpEL : grandTotal -> #grandTotal
        for (String key : vars.keySet()) {
            spel = spel.replaceAll("\\b" + java.util.regex.Pattern.quote(key) + "\\b", "#" + key);
        }

        StandardEvaluationContext ctx = new StandardEvaluationContext();
        ctx.setVariables(vars);

        Boolean result = parser.parseExpression(spel).getValue(ctx, Boolean.class);
        return Boolean.TRUE.equals(result);
    }
}
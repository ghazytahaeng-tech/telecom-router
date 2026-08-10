package com.slicce.router;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MessageRouter {

    private final List<Rule> sortedRules;

    public MessageRouter(List<Rule> rules) {
        if (rules == null) {
            this.sortedRules = List.of();
        } else {

            this.sortedRules = rules.stream()
                    .filter(Rule::enabled)
                    .sorted(Comparator.comparingInt(Rule::id))
                    .toList();
        }
    }


    public Optional<String> findDestination(Message message) {
        if (message == null) {
            return Optional.empty();
        }

        return sortedRules.stream()
                .filter(rule -> rule.matches(message))
                .map(Rule::destination)
                .findFirst();
    }
}
package org.uscope.core.path;

import org.uscope.core.result.ConstraintSlack;

import java.util.List;

public record ValidationResult(boolean valid, String message, PathEvaluation evaluation, List<ConstraintSlack> slacks) {
}

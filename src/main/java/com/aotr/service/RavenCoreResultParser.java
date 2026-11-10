package com.aotr.service;
import java.util.regex.*;
public class RavenCoreResultParser {
 private static final Pattern P=Pattern.compile("^RAVEN_CORE_RESULT: score=(\\d{1,3})/100 \\| (PASS|FAIL)$");
 public record Result(int score, boolean passed, String line) {}
 public Result parse(String raw) {
  if(raw==null || raw.contains("\n") || raw.contains("\r")) throw new IllegalArgumentException("Malformed Raven Core result");
  Matcher m=P.matcher(raw);
  if(!m.matches()) throw new IllegalArgumentException("Malformed Raven Core result");
  int score=Integer.parseInt(m.group(1)); if(score>100) throw new IllegalArgumentException("Raven Core score out of range");
  return new Result(score,"PASS".equals(m.group(2)),raw);
 }
}

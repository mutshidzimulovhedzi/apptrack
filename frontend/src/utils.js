export const STATUSES = ["NOT_APPLIED", "APPLIED", "ASSESSMENT", "INTERVIEW", "OFFER", "REJECTED"];

export const TYPES = [
  ["BURSARY", "Bursary"],
  ["INTERNSHIP", "Internship"],
  ["GRADUATE_PROGRAMME", "Graduate programme"],
  ["VACATION_WORK", "Vacation work"],
];

// "GRADUATE_PROGRAMME" -> "Graduate programme"
export const nice = (s) => s.toLowerCase().replace(/_/g, " ").replace(/^./, (c) => c.toUpperCase());

// Whole days from today until the deadline (negative = closed).
export function daysLeft(dateStr) {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return Math.round((new Date(dateStr + "T00:00:00") - today) / 86400000);
}

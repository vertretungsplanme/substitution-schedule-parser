/*
 * substitution-schedule-parser - Java library for parsing schools' substitution schedules
 * Copyright (c) 2016 Johan v. Forstner
 *
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package me.vertretungsplan.objects;

import me.vertretungsplan.utils.SubstitutionTextUtils;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents one substitution on a {@link SubstitutionSchedule}
 *
 * <p>The optional {@link #getStartTime() start}/{@link #getEndTime() end time} are part of
 * {@link #equals(Object)}, {@link #hashCode()} and the {@code equalsExcluding*} methods: a change of the
 * time alone is therefore detected by equality, and substitutions that differ only in their times are no
 * longer merged by {@link SubstitutionScheduleDay#addSubstitution(Substitution)}.
 *
 * <p>Migration note for consumers that compare schedules: as soon as a source starts delivering times,
 * the substitutions of the previously stored schedule (without a time) compare as edited. The first
 * update after such a change therefore reports every substitution of the affected schedules as changed
 * (the server turns that into a single, large diff plus push).
 */
public class Substitution implements Cloneable {

    private Set<String> classes;
    private String lesson;
    private String type;
    private String subject;
    private String previousSubject;
    private Set<String> teachers;
    private Set<String> previousTeachers;
    private String room;
    private String previousRoom;
    private String desc;
    private String color;
    private String substitutionFrom;
    private String teacherTo;
    private String startTime;
    private String endTime;

    public Substitution() {
        classes = new HashSet<>();
        teachers = new HashSet<>();
        previousTeachers = new HashSet<>();
    }

    /**
     * Creates a copy of a substitution with a different set of classes
     *
     * @param substitution the substitution to copy
     * @param classes      the set of classes to use
     */
    public Substitution(Substitution substitution, Set<String> classes) {
        this.classes = classes;
        this.lesson = substitution.lesson;
        this.type = substitution.type;
        this.subject = substitution.type;
        this.previousSubject = substitution.previousSubject;
        this.teachers = substitution.teachers;
        this.previousTeachers = substitution.previousTeachers;
        this.room = substitution.room;
        this.previousRoom = substitution.previousRoom;
        this.desc = substitution.desc;
        this.color = substitution.color;
        this.substitutionFrom = substitution.substitutionFrom;
        this.teacherTo = substitution.teacherTo;
        this.startTime = substitution.startTime;
        this.endTime = substitution.endTime;
    }

    /**
     * @return A text describing the substitution (designed to be shown together with class, type and lesson)
     */
    public String getText() {
        return SubstitutionTextUtils.getText(this);
    }

    /**
     * @return A text describing the substitution (designed to be shown together with
     * {@link #getPreviousAndCurrentTeacherText()}, type and
     * lesson)
     */
    public String getTeacherText() {
        return SubstitutionTextUtils.getTeacherText(this);
    }

    /**
     * @return A text describing the current and previous teacher
     */
    public String getPreviousAndCurrentTeacherText() {
        return SubstitutionTextUtils.getTeachers(this);
    }

    /**
     * Get the classes this substitution applies for
     *
     * @return the classes
     */
    public Set<String> getClasses() {
        return classes;
    }

    /**
     * Set the classes this substitution applies for. Required.
     *
     * @param classes the classes to set
     */
    public void setClasses(Set<String> classes) {
        this.classes = classes;
    }

    /**
     * Get the lesson which this substitution is for.
     *
     * Keep it short, the recommended format is e.g. "1" for single lessons and "5-6" for multiple lessons. But some
     * schools use different ways to name their lessons.
     *
     * @return the lesson
     */
    public String getLesson() {
        return lesson;
    }

    /**
     * Set the lesson which this substitution is for.
     *
     * Keep it short, the recommended format is e.g. "1" for single lessons and "5-6" for multiple lessons. But some
     * schools use different ways to name their lessons. Required.
     *
     * @param lesson the lesson
     */
    public void setLesson(String lesson) {
        this.lesson = lesson;
    }

    /**
     * Get the type of this substitution. Something like "substitution",
     * "cancellation", "different room" ("Vertretung", "Entfall", "anderer Raum") etc.
     *
     * @return the type
     */
    public String getType() {
        return type;
    }

    /**
     * Set the type of this substitution. Something like "substitution", "cancellation", "different room"
     * ("Vertretung", "Entfall", "anderer Raum") etc. Required.
     *
     * @param type the type to set
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Get the subject that will be taught in this lesson.
     *
     * @return the subject
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Set the subject that will be taught in this lesson.
     *
     * @param subject the subject to set
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * Get the subject that would have been taught in this lesson according to the regular schedule.
     *
     * @return the previous subject
     */
    public String getPreviousSubject() {
        return previousSubject;
    }

    /**
     * Set the subject that would have been taught in this lesson according to the regular schedule.
     *
     * @param previousSubject the previous subject to set
     */
    public void setPreviousSubject(String previousSubject) {
        this.previousSubject = previousSubject;
    }

    /**
     * Get the teacher giving this lesson. Abbreviations are used in most cases.
     * If there are multiple teachers, they are returned as a comma-separated list. See also {@link #getTeachers()}.
     *
     * @return the teacher
     */
    public String getTeacher() {
        return teachers.size() > 0 ? SubstitutionTextUtils.joinTeachers(teachers) : null;
    }

    /**
     * Get the teachers giving this lesson. Abbreviations are used in most cases.
     *
     * @return the teachers
     */
    public Set<String> getTeachers() {
        return teachers;
    }

    /**
     * Set the teacher giving this lesson. Abbreviations are used in most cases.
     * If there are multiple teachers, use {@link #setTeachers(Set)} instead.
     *
     * @param teacher the teacher to set
     */
    public void setTeacher(String teacher) {
        teachers.clear();
        if (teacher != null) teachers.add(teacher);
    }

    /**
     * Set the teachers giving this lesson. Abbreviations are used in most cases.
     *
     * @param teachers the teachers to set
     */
    public void setTeachers(Set<String> teachers) {
        this.teachers = teachers;
    }

    /**
     * Get the teacher who would have given this lesson according to the regular schedule. Abbreviations are used in
     * most cases.
     * If there are multiple teachers, they are returned as a comma-separated list. See also
     * {@link #getPreviousTeachers()}.
     *
     * @return the previous teacher
     */
    public String getPreviousTeacher() {
        return previousTeachers.size() > 0 ? SubstitutionTextUtils.joinTeachers(previousTeachers) : null;
    }

    /**
     * Get the teachers who would have given this lesson according to the regular schedule. Abbreviations are used in
     * most cases.
     *
     * @return the previous teachers
     */
    public Set<String> getPreviousTeachers() {
        return previousTeachers;
    }

    /**
     * Set the teacher who would have given this lesson according to the regular schedule. Abbreviations are used in
     * most cases.
     * If there are multiple teachers, use {@link #setPreviousTeachers(Set)} instead.
     *
     * @param previousTeacher the previous teacher to set
     */
    public void setPreviousTeacher(String previousTeacher) {
        previousTeachers.clear();
        if (previousTeacher != null) previousTeachers.add(previousTeacher);
    }

    /**
     * Set the teachers who would have given this lesson according to the regular schedule. Abbreviations are used in
     * most cases.
     *
     * @param previousTeachers the previous teachers to set
     */
    public void setPreviousTeachers(Set<String> previousTeachers) {
        this.previousTeachers = previousTeachers;
    }

    /**
     * Get the room in which this lesson will be taught.
     *
     * @return the room
     */
    public String getRoom() {
        return room;
    }

    /**
     * Set the room in which this lesson will be taught.
     *
     * @param room the room to set
     */
    public void setRoom(String room) {
        this.room = room;
    }

    /**
     * Get the room in which this lesson would have been taught according to the regular schedule.
     *
     * @return the previous room
     */
    public String getPreviousRoom() {
        return previousRoom;
    }

    /**
     * Set the room in which this lesson would have been taught according to the regular schedule.
     *
     * @param previousRoom the previous room to set
     */
    public void setPreviousRoom(String previousRoom) {
        this.previousRoom = previousRoom;
    }

    /**
     * Get an additional description of this substitution, such as "tasks on page 42" or "moved to 6th lesson."
     *
     * @return the description
     */
    public String getDesc() {
        if (getSubstitutionFrom() == null) {
            return desc;
        } else {
            String appendSubstitutionFrom = "Verlegt von " + getSubstitutionFrom();
            if (desc == null) {
                return appendSubstitutionFrom;
            } else if (desc.indexOf(appendSubstitutionFrom) == -1) {
                return desc + "\n" + appendSubstitutionFrom;
            } else {
                return desc;
            }
        }
    }

    /**
     * Set an additional description of this substitution, such as "tasks on page 42" or "moved to 6th lesson."
     *
     * @param desc the description to set
     */
    public void setDesc(String desc) {
        this.desc = desc;
    }

    /**
     * Get the color in which this substitution should be shown on the schedule as hexadecimal representation (such
     * as {@code #FF0000} for red).
     *
     * @return the color to set
     */
    public String getColor() {
        return color;
    }

    /**
     * Set the color in which this substitution should be shown on the schedule as hexadecimal representation (such
     * as {@code #FF0000} for red). Normally, this should only be done by
     * {@link me.vertretungsplan.parser.ColorProvider}.
     * Required.
     *
     * @param color the color to set
     */
    public void setColor(String color) {
        this.color = color;
    }

    /**
     * Get the "substitution from" ("Vertr. von") value. This can be found on some Untis schedules when a lesson was
     * moved to another lesson or day and determines the date and lesson where this lesson would have been taught
     * according to the normal schedule.
     *
     * @return the substitution from
     */
    public String getSubstitutionFrom() {
        return substitutionFrom;
    }

    /**
     * Set the "substitution from" ("Vertr. von") value. This can be found on some Untis schedules when a lesson was
     * moved to another lesson or day and determines the date and lesson where this lesson would have been taught
     * according to the normal schedule.
     *
     * @param substitutionFrom the substitution from to set
     */
    public void setSubstitutionFrom(String substitutionFrom) {
        this.substitutionFrom = substitutionFrom;
    }

    /**
     * Get the "teacher to" ("(Le.) nach") value. This can be found on some Untis schedules when a lesson was
     * moved to another lesson or day and determines the date and lesson where this lesson will be taught instead.
     *
     * @return the teacher to
     */
    public String getTeacherTo() {
        return teacherTo;
    }

    /**
     * Set the "teacher to" ("(Le.) nach") value. This can be found on some Untis schedules when a lesson was
     * moved to another lesson or day and determines the date and lesson where this lesson will be taught instead.
     *
     * @param teacherTo the teacher to to set
     */
    public void setTeacherTo(String teacherTo) {
        this.teacherTo = teacherTo;
    }

    /**
     * Get the start time of this substitution, if the source provides explicit lesson times.
     *
     * Optional: {@code null} when the source gives no time (most schools only provide the lesson
     * number). The format is free-form and defined by the parser that fills it, e.g. {@code "08:00"}.
     *
     * @return the start time
     */
    public String getStartTime() {
        return startTime;
    }

    /**
     * Set the start time of this substitution. Optional.
     *
     * @param startTime the start time to set
     */
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    /**
     * Get the end time of this substitution, if the source provides explicit lesson times.
     *
     * Optional: {@code null} when the source gives no time (most schools only provide the lesson
     * number). The format is free-form and defined by the parser that fills it, e.g. {@code "08:45"}.
     *
     * @return the end time
     */
    public String getEndTime() {
        return endTime;
    }

    /**
     * Set the end time of this substitution. Optional.
     *
     * @param endTime the end time to set
     */
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    /**
     * A ready-to-display string for the lesson time, e.g. {@code "08:00 bis 08:45 Uhr"}.
     *
     * Built from {@link #getStartTime()}/{@link #getEndTime()}, only the side that is set when just
     * one is, and {@code null} when neither is. The format (the separator and the "Uhr" suffix) is
     * owned here, so every consumer - apps, widgets, server - shows the same text and none of them
     * has to know the raw values.
     *
     * @return the display text, or null when the source provides no explicit lesson times
     */
    public String getTimeText() {
        return SubstitutionTextUtils.getTimeText(this);
    }

    /**
     * Check if this substitution equals another one, but excluding the type.
     *
     * @param o the substitution (or other object) to compare
     * @return boolean indicating whether all fields of the two substitutions, excluding the classes, are equal
     */
    @SuppressWarnings("NegatedConditionalExpression")
    public boolean equalsExcludingType(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Substitution that = (Substitution) o;

        return new EqualsBuilder()
                .append(lesson, that.lesson)
                .append(classes, that.classes)
                .append(subject, that.subject)
                .append(previousSubject, that.previousSubject)
                .append(teachers, that.teachers)
                .append(previousTeachers, that.previousTeachers)
                .append(room, that.room)
                .append(previousRoom, that.previousRoom)
                .append(getDesc(), that.getDesc())
                .append(substitutionFrom, that.substitutionFrom)
                .append(teacherTo, that.teacherTo)
                .append(startTime, that.startTime)
                .append(endTime, that.endTime).isEquals();
    }

    /**
     * Check if this substitution equals another one, but excluding the classes. This is used to merge two
     * substitutions with the same data and different classes automatically.
     *
     * @param o the substitution (or other object) to compare
     * @return boolean indicating whether all fields of the two substitutions, excluding the classes, are equal
     */
    @SuppressWarnings("NegatedConditionalExpression")
    public boolean equalsExcludingClasses(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Substitution that = (Substitution) o;

        return new EqualsBuilder()
                .append(lesson, that.lesson)
                .append(type, that.type)
                .append(subject, that.subject)
                .append(previousSubject, that.previousSubject)
                .append(teachers, that.teachers)
                .append(previousTeachers, that.previousTeachers)
                .append(room, that.room)
                .append(previousRoom, that.previousRoom)
                .append(getDesc(), that.getDesc())
                .append(color, that.color)
                .append(substitutionFrom, that.substitutionFrom)
                .append(teacherTo, that.teacherTo)
                .append(startTime, that.startTime)
                .append(endTime, that.endTime).isEquals();
    }

    /**
     * Check if this substitution equals another one, but excluding the teachers. This is used to merge two
     * substitutions with the same data and different teachers automatically.
     *
     * @param o the substitution (or other object) to compare
     * @return boolean indicating whether all fields of the two substitutions, excluding the teachers, are equal
     */
    @SuppressWarnings("NegatedConditionalExpression")
    public boolean equalsExcludingTeachers(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Substitution that = (Substitution) o;

        return new EqualsBuilder()
                .append(lesson, that.lesson)
                .append(type, that.type)
                .append(subject, that.subject)
                .append(previousSubject, that.previousSubject)
                .append(classes, that.classes)
                .append(previousTeachers, that.previousTeachers)
                .append(room, that.room)
                .append(previousRoom, that.previousRoom)
                .append(getDesc(), that.getDesc())
                .append(color, that.color)
                .append(substitutionFrom, that.substitutionFrom)
                .append(teacherTo, that.teacherTo)
                .append(startTime, that.startTime)
                .append(endTime, that.endTime).isEquals();
    }

    /**
     * Check if this substitution equals another one, but excluding the previous teachers. This is used to merge two
     * substitutions with the same data and different previous teachers automatically.
     *
     * @param o the substitution (or other object) to compare
     * @return boolean indicating whether all fields of the two substitutions, excluding the previous teachers, are
     * equal
     */
    @SuppressWarnings("NegatedConditionalExpression")
    public boolean equalsExcludingPreviousTeachers(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Substitution that = (Substitution) o;

        return new EqualsBuilder()
                .append(lesson, that.lesson)
                .append(type, that.type)
                .append(subject, that.subject)
                .append(previousSubject, that.previousSubject)
                .append(teachers, that.teachers)
                .append(classes, that.classes)
                .append(room, that.room)
                .append(previousRoom, that.previousRoom)
                .append(getDesc(), that.getDesc())
                .append(color, that.color)
                .append(substitutionFrom, that.substitutionFrom)
                .append(teacherTo, that.teacherTo)
                .append(startTime, that.startTime)
                .append(endTime, that.endTime).isEquals();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Substitution that = (Substitution) o;

        return new EqualsBuilder()
                .append(lesson, that.lesson)
                .append(type, that.type)
                .append(subject, that.subject)
                .append(previousSubject, that.previousSubject)
                .append(teachers, that.teachers)
                .append(previousTeachers, that.previousTeachers)
                .append(classes, that.classes)
                .append(room, that.room)
                .append(previousRoom, that.previousRoom)
                .append(getDesc(), that.getDesc())
                .append(color, that.color)
                .append(substitutionFrom, that.substitutionFrom)
                .append(teacherTo, that.teacherTo)
                .append(startTime, that.startTime)
                .append(endTime, that.endTime).isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder()
                .append(lesson)
                .append(type)
                .append(subject)
                .append(previousSubject)
                .append(teachers)
                .append(previousTeachers)
                .append(classes)
                .append(room)
                .append(previousRoom)
                .append(desc)
                .append(color)
                .append(substitutionFrom)
                .append(teacherTo)
                .append(startTime)
                .append(endTime).toHashCode();
    }

    @Override
    public String toString() {
        return toString(SubstitutionSchedule.Type.STUDENT);
    }

    /**
     * Get a string representation of the substitution, using different wording depending on the type. Useful for
     * debugging (console output).
     *
     * @param type the type of the {@link SubstitutionSchedule}. Affects the format in which the fields are output
     * @return a string representation of this substitution
     */
    public String toString(SubstitutionSchedule.Type type) {
        String timeRange = formatTimeRange();
        String timePrefix = timeRange != null ? timeRange + " " : "";
        switch (type) {
            case STUDENT:
                return timePrefix + lesson + " " + getColor() + " " + classes.toString() + " " + getType() + " " + getText();
            case TEACHER:
                return timePrefix + lesson + " " + getColor() + " " + getPreviousAndCurrentTeacherText() + " " + getType() + " " + getTeacherText() +
                        " (" +
                        (substitutionFrom != null ? substitutionFrom : "") + "/" +
                        (teacherTo != null ? teacherTo : "") + ")";
            default:
                return null;
        }
    }

    /**
     * Formats the optional start and end time for the debug output, to be placed at the very start of the line.
     * Omitted entirely when both times are unset, so sources without explicit lesson times keep the previous output.
     * A missing side is shown as {@code ?}.
     *
     * @return e.g. {@code "08:00-08:45"}, {@code "08:00-?"}, {@code "?-08:45"}, or {@code null} when neither time is set
     */
    private String formatTimeRange() {
        if (startTime == null && endTime == null) {
            return null;
        }
        return (startTime != null ? startTime : "?") + "-" + (endTime != null ? endTime : "?");
    }

    public Substitution clone() throws CloneNotSupportedException {
        return (Substitution) super.clone();
    }
}

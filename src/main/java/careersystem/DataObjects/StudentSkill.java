package careersystem.DataObjects;

/*
 * name yunus
 * student id 2509986
 * links a skill to the rating a student gives it
 * makes sure the rating is between 1 and 5
 */

import careersystem.Exceptions.ValidationException;

// 1 is beginner and 5 is expert
public class StudentSkill {
    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;

    private final Skill skill;
    private int rating;
    // checks the rating first so a bad one never gets saved
    public StudentSkill(Skill skill, int rating) throws ValidationException {
        checkRating(rating);
        this.skill = skill;
        this.rating = rating;
    }

    public Skill getSkill() { return skill; }
    public int getRating() { return rating; }

    public void setRating(int rating) throws ValidationException {
        checkRating(rating);
        this.rating = rating;
    }

    private static void checkRating(int rating) throws ValidationException {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new ValidationException("Rating must be between " + MIN_RATING + " and " + MAX_RATING);
        }
    }

    // overrides the normal toString so the skill list shows the name and rating
    @Override
    public String toString() {
        return skill.getName() + " - " + rating + "/" + MAX_RATING;
    }
}
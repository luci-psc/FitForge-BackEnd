-- Optimistic locking for workouts.
--
-- Two concurrent edits to the same workout previously both succeeded, with the second silently
-- overwriting the first. Because updating a workout replaces its whole exercise list, interleaved
-- edits could also leave that list in a state neither request asked for.
--
-- Hibernate now checks this column in the WHERE clause of every workout UPDATE and raises a
-- conflict when it fails to match, instead of losing one of the two writes.
--
-- DEFAULT 0 gives every existing row a starting version; Hibernate maintains it from then on.
ALTER TABLE workout
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

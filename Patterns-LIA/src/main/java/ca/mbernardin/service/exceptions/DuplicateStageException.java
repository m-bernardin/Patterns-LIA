package ca.mbernardin.service.exceptions;

import ca.mbernardin.service.SceneManager;

/**
 * DuplicateStageException
 * Thrown when an attempt to create a stage for the same scene as another stage which is already open is made.
 * @author Mathieu Bernardin
 * @see SceneManager
 */
public class DuplicateStageException extends Exception{}

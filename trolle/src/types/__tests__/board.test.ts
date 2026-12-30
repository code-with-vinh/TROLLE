import { describe, it, expect } from 'vitest';
import { isPriority, isTask } from '../board';

describe('Board types validation and guards', () => {
  describe('isPriority', () => {
    it('should return true for valid Priority values', () => {
      expect(isPriority('Low')).toBe(true);
      expect(isPriority('Medium')).toBe(true);
      expect(isPriority('High')).toBe(true);
      expect(isPriority('Urgent')).toBe(true);
    });

    it('should return false for invalid Priority values', () => {
      expect(isPriority('LOW')).toBe(false);
      expect(isPriority('Invalid')).toBe(false);
      expect(isPriority(null)).toBe(false);
      expect(isPriority(123)).toBe(false);
    });
  });

  describe('isTask', () => {
    it('should return true for objects that match the Task structure minimum requirements', () => {
      const mockTask = {
        id: 'task-1',
        columnId: 'col-1',
        title: 'Work on tasks',
      };
      expect(isTask(mockTask)).toBe(true);
    });

    it('should return false for objects that miss required fields', () => {
      const invalidTask = {
        id: 'task-1',
      };
      expect(isTask(invalidTask)).toBe(false);
    });

    it('should return false for non-objects', () => {
      expect(isTask(null)).toBe(false);
      expect(isTask(undefined)).toBe(false);
      expect(isTask('some string')).toBe(false);
    });
  });
});

package org.example.command;

import org.example.model.Grid;

public class GenerateCodeCommand implements Command {
    private final Grid grid;

    public GenerateCodeCommand(Grid grid) {
        this.grid = grid;
    }

    @Override
    public void execute() {
        System.out.println(grid.generateJavaCode());
    }
}
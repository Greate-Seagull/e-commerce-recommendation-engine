package com.uit.common_models;

import picocli.CommandLine;

import java.util.ArrayList;
import java.util.List;

public class PicocliRecommendationArgsParser {
    private final PicocliRecommendationArgsContract cliContract;
    private final CommandLine cliParser;
    private final EnvRecommendationArgs envArgs;

    private final List<String> errors = new ArrayList<>();

    public PicocliRecommendationArgsParser() {
        this.envArgs = new  EnvRecommendationArgs();
        this.cliContract = new PicocliRecommendationArgsContract();
        this.cliParser = new CommandLine(cliContract);
        this.cliParser.setParameterExceptionHandler(
                (e, cmdArgs) -> {
                    this.errors.add(e.getMessage());
                    return 0;
                }
        );
    }

    public RecommendationArgs parse(String[] args) throws GeneralException {
        this.errors.clear();
        this.envArgs.collect(this.errors::add);
        this.cliParser.execute(args);
        if (!errors.isEmpty())
            throw new GeneralException(errors);
        return parse(this.envArgs, this.cliContract);
    }

    private RecommendationArgs parse(EnvRecommendationArgs envArgs, PicocliRecommendationArgsContract cliContract) {
        return new RecommendationArgs(
                new RecommendationArgs.DatabaseArgs(
                        cliContract.getLoadTableName(),
                        cliContract.getSaveTableName(),
                        cliContract.getUserIdCol(),
                        cliContract.getItemIdCol(),
                        cliContract.getRatingInputCol(),
                        cliContract.getRatingOutputCol()
                ),
                new RecommendationArgs.DatabaseConnectionArgs(
                        envArgs.getUrl(),
                        envArgs.getUsername(),
                        envArgs.getPassword(),
                        envArgs.getDriver()
                ),
                cliContract.getTopK()
        );
    }
}

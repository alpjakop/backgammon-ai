package reinforcementlearning;

import backgammon.Board;
import backgammon.Game;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.dataset.adapter.SingletonMultiDataSetIterator;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.learning.config.Adam;
import org.nd4j.linalg.lossfunctions.LossFunctions;
import org.nd4j.linalg.dataset.api.iterator.MultiDataSetIterator;
import org.nd4j.linalg.dataset.MultiDataSet;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NeuralNetwork {
    private MultiLayerNetwork network;

    public NeuralNetwork() {
        int numInputs = 445;
        int numOutputs = 1;
        int numHiddenNodes = 200;
        double learningRate = 0.01;

        // Create a neural network configuration with one input layer, one hidden layer, and one output layer
        NeuralNetConfiguration.ListBuilder builder = new NeuralNetConfiguration.Builder()
                .seed(123)
                .updater(new Adam(learningRate))
                .weightInit(WeightInit.XAVIER)
                .list()
                .layer(new DenseLayer.Builder()
                        .nIn(numInputs)
                        .nOut(numHiddenNodes)
                        .activation(Activation.SIGMOID)
                        .build())
                .layer(new OutputLayer.Builder()
                        .nIn(numHiddenNodes)
                        .nOut(numOutputs)
                        .activation(Activation.SIGMOID)
                        .lossFunction(LossFunctions.LossFunction.MSE)
                        .build());

        network = new MultiLayerNetwork(builder.build());
        network.init();
    }

    public double[] entryVector(Board board, Game game) {
        // Create a new array of length 445 to store the feature vector
        double[] featureVector = new double[445]; // 9*2*24 + 6*2 + 1 (turn (0 for white and 1 for black)) = 445

        // Get the current state of the game board
        int[] points = board.getPoints(); // positions of stones
        int[] bar = board.getBar(); // number stones on the bar
        int turn = game.getTurn(); // white turn = 0, black turn = 1

        // Check that the points array and the bar array is the expected length
        if (points.length != 432) {
            throw new IllegalArgumentException("Invalid points array length: " + points.length);
        }

        if (bar.length != 12) {
            throw new IllegalArgumentException("Invalid bar array length: " + bar.length);
        }

        // Loop through each position on the board (i.e., each point) and encode the position of each stone as a feature
        for (int i = 0; i < 432; i++) {
            featureVector[i] = points[i];
        }

        // Loop through each stone on the bar
        for (int i = 432; i < 444; i++) {
            featureVector[i] = bar[i - 432];
        }

        // Add the turn to the feature vector
        featureVector[444] = turn;

        // Return the final feature vector
        return featureVector;
    }

    public void trainData(HashMap<INDArray, INDArray> trainingData) {
        // On peut customiser le nb d'epochs
        int numEpochs = 10;
        List<INDArray> inputList = new ArrayList<>();
        List<INDArray> outputList = new ArrayList<>();

        //On extrait les donnees de notre hashmap pour les mettre dans la bonne forme
        for (Map.Entry<INDArray, INDArray> entry : trainingData.entrySet()) {
            INDArray input = entry.getKey();
            INDArray output = entry.getValue();
            inputList.add(input);
            outputList.add(output);
        }

        INDArray inputs = Nd4j.vstack(inputList);
        INDArray outputs = Nd4j.vstack(outputList);

        for (int epoch = 0; epoch < numEpochs; epoch++) {
            network.fit(inputs, outputs);
        }
    }


    public double predictDouble(double[] featureVector) {
        INDArray input = Nd4j.create(featureVector).reshape(1, featureVector.length);
        INDArray output = network.output(input);
        return output.getDouble(0);
    }

    public INDArray getOutput(INDArray input) {
        return network.output(input);
    }


}
from queue import PriorityQueue
from dataclasses import dataclass
import numpy as np
import sys
import os 
@dataclass
class Edge:
    source: 'Node'
    destination: 'Node'
    symbol: str
    component_value  : int
    Vsource : int = 0  #has voltage source on the branch
    Csource : int = 0 #has current source on the branch
    weight: int = 1

    def __lt__(self, other):
        # if self.weight == other.weight :
        #     return ord(self.symbol) < ord(other.symbol)
        return self.weight < other.weight


class Node:
    def __init__(self, data):
        self.data = data
        self.visited = False
        self.processed = False  # Add processed flag for directed graph
        self.neighbors = set()

    def add_neighbor(self, node):
        self.neighbors.add(node)


class KruskalAlgorithm:
    def __init__(self, graph):
        self.graph = PriorityQueue()
        for edge in graph:
            self.graph.put(edge)
        self.Nodes = self.get_Nodes()
        self.nNodes = len(self.Nodes)

    def run(self):
        spanning_tree = []
        while len(spanning_tree) < self.nNodes - 1:
            edge = self.graph.get()
            self.restore_graph(spanning_tree + [edge])
            if not self.has_cycle():
                spanning_tree.append(edge)

        self.print_minimum_spanning_tree(spanning_tree)
        return spanning_tree, self.nNodes

    def print_minimum_spanning_tree(self, spanning_tree):
        min_weight = sum(edge.weight for edge in spanning_tree)
        

    def restore_graph(self, temp_tree):
        for Node in self.Nodes:
            Node.visited = False
            Node.neighbors = set()

        for edge in temp_tree:
            edge.source.add_neighbor(edge.destination)

    def get_Nodes(self):
        all_Nodes = [edge.source for edge in self.graph.queue] + \
            [edge.destination for edge in self.graph.queue]
        return list(set(all_Nodes))

    def has_cycle(self):
        def has_cycle_util(node, visited, parent):
            visited.add(node)

            for neighbor in node.neighbors:
                if neighbor not in visited:
                    if has_cycle_util(neighbor, visited, node):
                        return True
                # If the neighbor is visited and not the parent of the current node (exclude direct parent)
                elif neighbor != parent:
                    return True

            return False

        for node in self.Nodes:
            visited = set()
            if has_cycle_util(node, visited, None):
                return True

        return False

        return False

    def is_acyclic_connected_tree(self, spanning_tree):
        # Check for connectedness
        visited = set()

        def dfs(Node):
            visited.add(Node)
            for neighbor in Node.neighbors:
                if neighbor not in visited:
                    dfs(neighbor)

        dfs(spanning_tree[0].source)
        if len(visited) != len(self.Nodes):
            return False

        # Check for acyclic property
        return len(spanning_tree) == self.nNodes - 1


class NetworkTopologyMetrics:
    def __init__(self, graph ,nodes, Tie , auto ) -> None:
        self.Tie = Tie 
        self.graph = graph
        self.nodes = nodes
        if auto == 'on' :  
            self.Tree, self.n_Nodes = KruskalAlgorithm(graph).run()
        else : 
            self.Tree = [graph[ord(val)-97] for  val in auto[3:] ]
            self.n_Nodes = len(self.Tree) + 1
        self.Tree = sorted(self.Tree, key=lambda x: x.symbol)
        self.CoTree = sorted(
            [edge for edge in graph if edge not in self.Tree], key=lambda x: x.symbol)
        self.A = np.zeros((self.n_Nodes, len(graph)))
        self.Z_B = np.zeros((len(self.graph) , len(self.graph)))
        self.Y_B = np.zeros((len(self.graph),len(self.graph)))
        self.E_B = np.empty((len(self.graph),1))
        self.I_B = np.empty((len(self.graph),1))
        self.make_Matrices_out_of_graph()
        self.A_T, self.A_L = self.divide_A()
        self.C = np.empty((len(self.Tree), len(graph)))
        self.C_L, self.C_T = self.make_C()
        self.B = np.empty((len(self.CoTree), len(graph)))
        self.B_L, self.B_T = self.make_B()

    def make_Matrices_out_of_graph(self):
        for edge in self.graph:
            #making of A (incedence matrix)
            self.A[self.nodes.index(edge.source)
                   ][self.graph.index(edge)] = 1
            self.A[self.nodes.index(edge.destination)
                   ][self.graph.index(edge)] = -1
            if self.Tie : 
                self.Z_B[self.graph.index(edge)
                ][self.graph.index(edge)] = edge.component_value # making of Z_B matrix of impedace of branches
            else : 
                self.Y_B[self.graph.index(edge)
                ][self.graph.index(edge)] = edge.component_value # making of Z_B matrix of impedace of branches
                
            self.E_B[self.graph.index(edge),] = edge.Vsource
            self.I_B[self.graph.index(edge),] = edge.Csource

    def make_C(self):
        C_L = np.matmul(np.linalg.inv(self.A_T), self.A_L)
        C_T = np.eye(len(self.Tree))
        for edge, idx in zip(self.Tree, range(len(self.Tree))):
            self.C[:, self.graph.index(edge)] = C_T[:, idx]
        for edge, idx in zip(self.CoTree, range(len(self.CoTree))):
            self.C[:, self.graph.index(edge)] = C_L[:, idx]
        return C_L, C_T

    def make_B(self):
        B_T = -self.C_L.T
        B_L = np.eye(len(self.CoTree))
        for edge, idx in zip(self.Tree, range(len(self.Tree))):
            self.B[:, self.graph.index(edge)] = B_T[:, idx]
        for edge, idx in zip(self.CoTree, range(len(self.CoTree))):
            self.B[:, self.graph.index(edge)] = B_L[:, idx]
        return B_L, B_T

    def is_singular(self, matrix):
        determinant = np.linalg.det(matrix)
        return np.isclose(determinant, 0.0)
    def divide_A(self):
        A_T = self.A[:, [self.graph.index(edge) for edge in self.Tree]][:len(self.Tree), :]
        
        poss = None
        if self.is_singular(A_T) :
        # Iterate through the sorted CoTree and try adding each branch to the Tree
            for i in range(len(self.Tree)) : 
                for edge in self.CoTree:
                    poss = self.Tree.pop(i)
                    self.Tree.append(edge)
                    self.Tree = sorted(self.Tree, key=lambda x: x.symbol)

                    # Update A_T indices after adding a branch to the Tree
                    A_T_new = self.A[:, [self.graph.index(edge) for edge in self.Tree]][:len(self.Tree), :]
    #                print([x.symbol for x in self.Tree])
    #                print(A_T_new)
    #                print(np.linalg.det(A_T_new))
                    # Check if the new A_T matrix remains non-singular
                    if not self.is_singular(A_T_new):
                        # If non-singular, update A_T and remove the corresponding columns from A_L
    #                    print('we make it here ')
                        A_T = A_T_new 
                        break 
                else:
                    # If singular, remove the branch from Tree
                    self.CoTree = sorted(
                    [edge for edge in self.graph if edge not in self.Tree], key=lambda x: x.symbol)
                if not self.is_singular(A_T):
                    break 
        self.CoTree = sorted(
            [edge for edge in self.graph if edge not in self.Tree], key=lambda x: x.symbol)
        A_L = self.A[:, [self.graph.index(edge) for edge in self.CoTree]][:len(self.Tree), :]
#        print([x.symbol for x in self.Tree])
#        print(A_T )
#        print([x.symbol for x in self.CoTree])
#        print(A_L)
        for edge in self.Tree:
            print(f"{edge.symbol}",end=' ')
        print('---')
        return A_T, A_L


    def isSquare(self, m):
        return all(len(row) == len(m) for row in m)

    def solve(self) : 
        if self.Tie :
            I_L = np.matmul(np.linalg.inv(np.matmul(np.matmul(self.B ,self.Z_B ),self.B.T)),
                            np.subtract(np.matmul(self.B ,self.E_B),np.matmul(np.matmul(self.B, self.Z_B),self.I_B)))
            J_B = np.matmul(self.B.T , I_L)
            V_B = np.subtract(np.matmul(self.Z_B , np.add(J_B , self.I_B)),self.E_B)
            return  np.round(J_B,3) ,np.round( V_B ,3 )
        else : 
            E_N = np.matmul(np.linalg.inv(np.matmul(np.matmul(self.C ,self.Y_B ),self.C.T)),
                            np.subtract(np.matmul(self.C ,self.I_B),np.matmul(np.matmul(self.C, self.Y_B),self.E_B)))
            V_B = np.matmul(self.C.T , E_N)
            J_B = np.subtract(np.matmul(self.Y_B , np.add(V_B , self.E_B)),self.I_B)
            return  np.round(J_B,3) ,np.round( V_B ,3 )
    def solveOtherWay (self) : 
        if self.Tie :
            E_N = np.matmul(np.linalg.inv(np.matmul(np.matmul(self.C ,self.Y_B ),self.C.T)),
                            np.subtract(np.matmul(self.C ,self.I_B),np.matmul(np.matmul(self.C, self.Y_B),self.E_B)))
            V_B = np.matmul(self.C.T , E_N)
            J_B = np.subtract(np.matmul(self.Y_B , np.add(V_B , self.E_B)),self.I_B)
            return  np.round(J_B,3) ,np.round( V_B ,3 ) 
        else : 
            I_L = np.matmul(np.linalg.inv(np.matmul(np.matmul(self.B ,self.Z_B ),self.B.T)),
                            np.subtract(np.matmul(self.B ,self.E_B),np.matmul(np.matmul(self.B, self.Z_B),self.I_B)))
            J_B = np.matmul(self.B.T , I_L)
            V_B = np.subtract(np.matmul(self.Z_B , np.add(J_B , self.I_B)),self.E_B)
            return  np.round(J_B,3) ,np.round( V_B ,3 )
        

def read_graph_info(file_path):
    nodes = []
    branches = []

    with open(file_path, 'r') as file:
        current_section = None

        for line in file:
            line = line.strip()

            if line.startswith("Nodes:"):
                current_section = "Nodes"
            elif line.startswith("Branches:"):
                current_section = "Branches"
            elif line:
                if current_section == "Nodes":
                    # Assuming the format is "Node: label, X: x, Y: y"
                    parts = line.split(" ")
                    for data in parts : 
                        nodes.append(Node(data))
                elif current_section == "Branches":
                    # Assuming the format is "Branch: label, From Node: from_node, To Node: to_node"
                    parts = line.split(" ")
                    label = parts[0]
                    from_node = [node for node in nodes if node.data == parts[1]][0]
                    to_node = [node for node in nodes if node.data == parts[2]][0] 
                    component_val = parts[3]
                    VS_val = parts[4]
                    CS_val = parts[5]
                    branches.append(Edge(from_node, to_node, label,component_val , VS_val , CS_val))

    return nodes, branches
def convert_operations(x):
    return str(int(x))
if (__name__ == '__main__'):
    args = sys.argv
    mode = args[1]
    auto = args[2]
    infoPath = "/home/mo2men/Documents/eclipse-workspace/CircuitGraph/meta/graphInfo.txt"
    nodes , branshes = read_graph_info(infoPath)
    solver = NetworkTopologyMetrics(branshes ,nodes,  True if mode=='T' else False , auto )
    currents , voltages = solver.solve()
    print('         V            I ')
    for branch ,voltage ,current in zip(branshes,voltages ,currents) : 
        print(branch.symbol , voltage , current)
    with open("/home/mo2men/Documents/eclipse-workspace/CircuitGraph/meta/output.txt", "w") as file:
        file.write('A array : \n\n' )
        for row in solver.A:
            file.write(" , ".join(map(convert_operations, row)) + "\n")
        file.write('\nB_T array : \n\n' )
        for row in solver.B_T:
            file.write(" , ".join(map(convert_operations, row)) + "\n")
        file.write('\nB_L array : \n\n' )
        for row in solver.B_L:
            file.write(" , ".join(map(convert_operations, row)) + "\n")
        file.write('\nC_T array : \n\n' )
        for row in solver.C_T:
            file.write(" , ".join(map(convert_operations, row)) + "\n")
        file.write('\nC_L array : \n\n' )
        for row in solver.C_L:
            file.write(" , ".join(map(convert_operations, row)) + "\n")
        file.write('\nB array : \n\n' )
        for row in solver.B:
            file.write(" , ".join(map(convert_operations, row)) + "\n")
        file.write('\nC array : \n\n' )
        for row in solver.C:
            file.write(" , ".join(map(convert_operations, row)) + "\n")
    


